package midvightmirage.payload.client.handler.pack.block;

import com.mojang.datafixers.util.Pair;
import midvightmirage.payload.PayloadConstants;
import midvightmirage.payload.client.handler.pack.PackJsonReader;
import midvightmirage.payload.client.util.ConversionUtil;
import midvightmirage.payload.registry.block.BlockFactory;
import midvightmirage.payload.registry.block.PayloadBlocks;
import midvightmirage.payload.client.handler.PackInfo;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

public class BlockReader extends PackJsonReader<BlockInfo> {
    public static Map<String, BlockFactory<? extends Block>> blockTypes = new HashMap<>(){{
        put("minecraft:air", ctx -> new AirBlock(ctx.props()));
        put("minecraft:amethyst", ctx -> new AmethystBlock(ctx.props()));
        put("minecraft:anvil", ctx -> new AnvilBlock(ctx.props()));
        for (String i : List.of("stairs", "stair")) {
            put("minecraft:" + i, ctx -> new StairBlock(Blocks.STONE.defaultBlockState(), ctx.props()));
        }
        put("minecraft:slab", ctx -> new SlabBlock(ctx.props()));
    }};

    /*
    TODO: add custom block types
    public static void addBlockType(String name, BlockFactory<? extends Block> blockFactory) {
        blockTypes.put(name, blockFactory);
    }
     */

    public static final BlockReader INSTANCE = new BlockReader();

    public BlockReader() {
        super(BlockInfo.class);
    }

    @Override
    public void bootstrap(Path pack, PackInfo info) {
        Pair<Boolean, List<Path>> blocks = getItems(
                FabricLoader.getInstance().getGameDir().resolve("payload/packs")
                        .resolve(pack).resolve("data/blocks")
        );
        for (Path path : blocks.getSecond()) {
            try {
                loadItem(path);
            } catch (IOException e) {
                PayloadConstants.LOGGER.error(e.getLocalizedMessage());
            }
            BlockBehaviour.Properties props = BlockBehaviour.Properties.of();
            if (this.objectInfo.getProperties().getNoOcclusion())
                props.noOcclusion();
            if (this.objectInfo.getProperties().getSoundType() != null || !Objects.equals(this.objectInfo.getProperties().getSoundType(), "minecraft:stone"))
                props.sound(ConversionUtil.SoundTypeConversion.getSoundFromString(this.objectInfo.getProperties().getSoundType()));

            PayloadBlocks.INSTANCE.registerBlock(
                    Identifier.fromNamespaceAndPath(info.getPack().getId(), this.objectInfo.getId()),
                    getContext(this.objectInfo),
                    props,
                    this.objectInfo.getWithItem()
            );
        }
    }

    private BlockFactory<? extends Block> getContext(BlockInfo blockInfo) {
        String type = blockInfo.getType();
        return blockTypes.getOrDefault(type == null ? "minecraft:default" : type, ctx -> new Block(ctx.props()));
    }
}
