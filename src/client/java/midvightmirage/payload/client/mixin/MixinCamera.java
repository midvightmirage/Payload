package midvightmirage.payload.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import midvightmirage.payload.client.util.camera.CameraPositionHandler;
import midvightmirage.payload.client.util.camera.ducks.CameraDuck;
import midvightmirage.payload.util.enums.CameraType;
import midvightmirage.payload.util.enums.Easing;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Camera.class)
public abstract class MixinCamera implements CameraDuck {
    @Shadow private boolean detached;

    @Shadow @Final private Minecraft minecraft;

    @Shadow private Vec3 position;
    @Shadow @Final private Quaternionf rotation;

    @Shadow protected abstract void setPosition(double x, double y, double z);
    @Shadow protected abstract void setRotation(float yRot, float xRot);

    @Unique private Vec3 cameraCommand$setupPosition;
    @Unique private Quaternionf cameraCommand$setupRotation;
    @Unique private boolean cameraCommand$markerDirty;
    @Unique private long cameraCommand$setupTime;

    @WrapMethod(method = "alignWithEntity")
    private void cameraCommand$disableCameraAlignmentOnCameraFree(float partialTicks, Operation<Void> original) {
        if (CameraPositionHandler.type != CameraType.FREE) {
            original.call(partialTicks);
            return;
        }

        this.detached = !this.minecraft.options.getCameraType().isFirstPerson();

        if (cameraCommand$markerDirty) {
            cameraCommand$setupPosition = position;
            cameraCommand$setupRotation = rotation;
            cameraCommand$setupTime = System.nanoTime();
            cameraCommand$markerDirty = false;
        }

        if (CameraPositionHandler.easeTime != null && CameraPositionHandler.easeType != null) {
            float currentTime = (System.nanoTime() - cameraCommand$setupTime) / 1_000_000_000f;

            if (currentTime > CameraPositionHandler.easeTime) return;

            Easing e = CameraPositionHandler.easeType;

            float lerpTime = currentTime / CameraPositionHandler.easeTime;

            if (CameraPositionHandler.position != null) {
                Vec3 t3 = CameraPositionHandler.position;

                setPosition(
                        e.getEasedValue(lerpTime, cameraCommand$setupPosition.x, t3.x),
                        e.getEasedValue(lerpTime, cameraCommand$setupPosition.y, t3.y),
                        e.getEasedValue(lerpTime, cameraCommand$setupPosition.z, t3.z)
                );
            }

            if (CameraPositionHandler.rotation != null) {
                Vec2 t2 = CameraPositionHandler.rotation;

                Vector3f dir = cameraCommand$setupRotation.transform(new Vector3f(0, 0, 1));

                float pitch = (float) Math.toDegrees(-Math.asin(Math.clamp(dir.y, -1f, 1f)));
                float yaw   = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));

                setRotation(
                        e.getEasedValue(lerpTime, yaw,   t2.y),
                        e.getEasedValue(lerpTime, pitch, t2.x)
                );
            }
        }
    }

    @Override
    public void cameraCommand$makeHandlerDirty() {
        cameraCommand$markerDirty = true;
    }
}
