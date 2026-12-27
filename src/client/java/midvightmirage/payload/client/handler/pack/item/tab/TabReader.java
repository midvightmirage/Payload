package midvightmirage.payload.client.handler.pack.item.tab;

import com.mojang.datafixers.util.Pair;
import midvightmirage.payload.PayloadConstants;
import midvightmirage.payload.client.handler.pack.PackJsonReader;
import midvightmirage.payload.registry.item.PayloadItems;
import midvightmirage.payload.client.handler.PackInfo;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class TabReader extends PackJsonReader<TabInfo> {
    public static final TabReader INSTANCE = new TabReader();

    public TabReader() {
        super(TabInfo.class);
    }

    @Override
    public void bootstrap(Path pack, PackInfo info) {
        Path packPath = FabricLoader.getInstance().getGameDir().resolve("payload/packs")
                .resolve(pack).resolve("data/tabs");
        Pair<Boolean, List<Path>> items = getItems(packPath);
        if (!items.getFirst()) {
            PayloadConstants.LOGGER.warn("Directory \"{}\" doesn't exist.", packPath);
        }
        for (Path path : items.getSecond()) {
            try {
                loadItem(path);
            } catch (IOException e) {
                PayloadConstants.LOGGER.error("Failed to load tab {}", path, e);
                continue; // otherwise the previous tab gets registered again
            }

            TabInfo tab = objectInfo; // each lambda captures its own tab

            PayloadItems.PayloadCreativeModeTabs.Builder builder = new PayloadItems.PayloadCreativeModeTabs.Builder(
                    Identifier.fromNamespaceAndPath(info.getPack().getId(), tab.getId()),
                    FabricCreativeModeTab.builder()
                            .title(tab.getTitle())
                            .icon(() -> new ItemStack(getItem(tab.getIcon())))
                            .displayItems((_, output) -> {
                                for (String string : tab.getDisplayItems()) {
                                    output.accept(getItem(string));
                                }
                            })
                            .build()
            );
            PayloadItems.PayloadCreativeModeTabs.INSTANCE.registerGroup(builder);
        }
    }
    public static Item getItem(String item) {
        Identifier id = Identifier.tryParse(item);
        if (id != null) {
            Optional<Holder.Reference<Item>> itemReference = BuiltInRegistries.ITEM.get(id);
            if (itemReference.isPresent()) {
                return itemReference.get().value();
            }
        }
        throw new RuntimeException("Item with id: " + item + " not found");
    }
}
