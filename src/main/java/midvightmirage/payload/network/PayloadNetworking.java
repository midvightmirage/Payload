package midvightmirage.payload.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public class PayloadNetworking {
    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(CameraClearPayload.TYPE, CameraClearPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(FadePayload.TYPE, FadePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CameraPayload.TYPE, CameraPayload.CODEC);
    }
}
