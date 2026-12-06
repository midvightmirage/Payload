package midvightmirage.payload;

import midvightmirage.payload.registry.block.PayloadBlocks;
import midvightmirage.payload.registry.entity.PayloadEntities;
import midvightmirage.payload.registry.item.PayloadItems;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class Payload implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadBlocks.INSTANCE.bootstrap();
        PayloadItems.INSTANCE.bootstrap();
        PayloadItems.PayloadCreativeModeTabs.INSTANCE.bootstrap();
        PayloadEntities.INSTANCE.bootstrap();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(PayloadConstants.MOD_ID, path);
    }
}
