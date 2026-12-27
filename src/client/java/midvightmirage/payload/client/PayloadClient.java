package midvightmirage.payload.client;

import midvightmirage.payload.client.handler.PayloadHandler;
import net.fabricmc.api.ClientModInitializer;

public class PayloadClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        System.setProperty("java.awt.headless", "false");
        PayloadHandler.INSTANCE.bootstrap().join();

        PayloadClientNetworking.register();
    }
}
