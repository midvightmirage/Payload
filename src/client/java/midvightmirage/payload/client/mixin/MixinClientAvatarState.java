package midvightmirage.payload.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import midvightmirage.payload.client.util.camera.CameraPositionHandler;
import midvightmirage.payload.util.enums.CameraType;
import net.minecraft.client.entity.ClientAvatarState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ClientAvatarState.class)
public class MixinClientAvatarState {
    @WrapMethod(method = "getInterpolatedBob")
    private float cameraCommand$disableBobIfFreeCamera(float partialTicks, Operation<Float> original) {
        return CameraPositionHandler.type == CameraType.FREE ? 0 : original.call(partialTicks);
    }
}
