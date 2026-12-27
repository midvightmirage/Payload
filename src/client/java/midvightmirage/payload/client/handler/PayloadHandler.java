package midvightmirage.payload.client.handler;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.blaze3d.platform.NativeImage;
import midvightmirage.payload.PayloadConstants;
import midvightmirage.payload.client.handler.pack.block.BlockReader;
import midvightmirage.payload.client.handler.pack.block.type.BlockTypeReader;
import midvightmirage.payload.client.handler.pack.item.ItemReader;
import midvightmirage.payload.client.handler.pack.item.tab.TabReader;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.stream.Stream;

public class PayloadHandler {
    private PackInfo packInfo = new PackInfo();
    public static Map<Path, PackInfo> packInfos = new LinkedHashMap<>();
    private final Gson gson;
    public static final PayloadHandler INSTANCE = new PayloadHandler();
    public static List<Path> packs;

    public Map<Path, PackInfo> getPackInfos() {
        return packInfos;
    }

    /*
    public static Path getPackPathFromPack(PackInfo.Pack pack) {
        List<Pair<Path, PackInfo>> pairs = ConversionUtil.mapToPairs(packInfos);

        for (Pair<Path, PackInfo> pair : pairs) {
            if (pair.getSecond().getPack() == pack) {
                return pair.getFirst();
            }
        }

        return Path.of("");
    }
     */

    public PayloadHandler() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public static void createPayloadFolder() {
        Path payloadFolder = FabricLoader.getInstance().getGameDir().resolve("payload/packs");

        if (!Files.exists(payloadFolder)) {
            try {
                Files.createDirectories(payloadFolder);
                PayloadConstants.LOGGER.debug("Created folder: {}", payloadFolder);
            } catch (IOException e) {
                PayloadConstants.LOGGER.error(e.getLocalizedMessage());
            }
        }
    }

    public static List<Path> getFolders(Path directory) {
        List<Path> folders = new ArrayList<>();

        if (!Files.exists(directory) || !Files.isDirectory(directory)) {
            createPayloadFolder();
            return folders;
        }

        try (Stream<Path> stream = Files.list(directory)) {
            stream
                    .filter(Files::isDirectory)
                    .forEach(folders::add);
        } catch (IOException e) {
            PayloadConstants.LOGGER.error(e.getLocalizedMessage());
        }

        return folders;
    }

    public static List<Path> getFolders() {
        return getFolders(getPayloadPacksFolder());
    }

    public void loadPack(Path path) throws IOException {
        BufferedReader reader = Files.newBufferedReader(path.resolve("pack.json"));

        this.packInfo = this.gson.fromJson(reader, PackInfo.class);

        String packId = this.packInfo.getPack().getId();

        if (ids.contains(packId)) {
            throw new RuntimeException("Another pack already has the id of \"" + packId + "\"!");
        }

        ids.add(packId);

        String iconPath = this.packInfo.getPack().getIcon();

        if (iconPath != null) {
            afterInit.add(() -> {
                Identifier id = Identifier.fromNamespaceAndPath("payload_packs", packId);

                Path fullIconPath = path.resolve(iconPath);

                try (InputStream stream = Files.newInputStream(fullIconPath)) {
                    NativeImage image = NativeImage.read(stream);

                    Minecraft.getInstance().getTextureManager().registerProvider(
                            id,
                            new ExternalTextureProvider(
                                    TextureResources.from2dImage(
                                            () -> iconPath,
                                            image
                                    )
                            )
                    );
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }

    private final List<String> ids = new ArrayList<>();
    public static final List<Runnable> afterInit = new ArrayList<>();

    public static Path getPayloadPacksFolder() {
        return FabricLoader.getInstance().getGameDir().resolve("payload/packs");
    }

    /**
     * @deprecated Use {@link PayloadHandler#loadPack(Path)}
     */
    @Deprecated
    public void loadPack(String name) throws IOException {
        Path packPath = getPayloadPacksFolder().resolve(name).resolve("pack.json");

        loadPack(packPath);
    }

    @FunctionalInterface
    private interface ReaderTask {
        void run() throws IOException;
    }

    private static CompletableFuture<Void> read(CompletableFuture<Void> previous, ReaderTask task) {
        return previous.thenRunAsync(() -> {
            try {
                task.run();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    public CompletableFuture<Void> bootstrap() {
        ids.clear();
        afterInit.clear();
        packs = getFolders();

        CompletableFuture<Void> all = CompletableFuture.completedFuture(null);

        for (Path path : packs) {
            try {
                loadPack(path);
            } catch (IOException e) {
                PayloadConstants.LOGGER.error("Failed to load pack {}", path, e);
                continue;
            }

            PackInfo info = this.packInfo; // the field changes on the next iteration
            packInfos.put(path, info);

            if (info.getPack().getDependencies() != null) {
                for (String modId : info.getPack().getDependencies().keySet()) {
                    if (!FabricLoader.getInstance().isModLoaded(modId)) {
                        PayloadConstants.LOGGER.error("Mod ID \"{}\" isn't loaded.", modId);
                    }
                }
            }

            all = all.thenCompose(ignored -> {
                CompletableFuture<Void> items = read(CompletableFuture.completedFuture(null),
                        () -> ItemReader.INSTANCE.bootstrap(path, info));
                CompletableFuture<Void> blocks = read(items,
                        () -> BlockReader.INSTANCE.bootstrap(path, info));
                CompletableFuture<Void> tabs = read(blocks,
                        () -> TabReader.INSTANCE.bootstrap(path, info));
                CompletableFuture<Void> types = read(tabs,
                        () -> BlockTypeReader.INSTANCE.bootstrap(path, info));

                return types.exceptionally(error -> {
                    if (error.getCause() instanceof UncheckedIOException) {
                        PayloadConstants.LOGGER.error("Failed to read pack {}", path, error);
                        return null;
                    }
                    throw new CompletionException(error.getCause());
                });
            });
        }

        return all;
    }
}
