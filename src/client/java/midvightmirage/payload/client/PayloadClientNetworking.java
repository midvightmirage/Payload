package midvightmirage.payload.client;

import midvightmirage.payload.client.util.camera.CameraPositionHandler;
import midvightmirage.payload.client.util.camera.render.FadeEffect;
import midvightmirage.payload.network.CameraClearPayload;
import midvightmirage.payload.network.CameraPayload;
import midvightmirage.payload.network.FadePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class PayloadClientNetworking {
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(CameraClearPayload.TYPE, (_, _) -> {
            FadeEffect.reset();
            CameraPositionHandler.reset();
        });
        ClientPlayNetworking.registerGlobalReceiver(FadePayload.TYPE, (p, _) ->
                FadeEffect.start(p));
        ClientPlayNetworking.registerGlobalReceiver(CameraPayload.TYPE, (p, _) ->
                CameraPositionHandler.setPosition(p));
    }
}