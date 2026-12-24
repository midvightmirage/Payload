package midvightmirage.payload.client.util.camera;

import midvightmirage.payload.client.util.camera.ducks.CameraDuck;
import midvightmirage.payload.network.CameraPayload;
import midvightmirage.payload.util.enums.CameraType;
import midvightmirage.payload.util.enums.Easing;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class CameraPositionHandler {
    public static CameraType type;
    @Nullable public static Float easeTime;
    @Nullable public static Easing easeType;
    @Nullable public static Vec3 position;
    @Nullable public static Vec2 rotation;

    public static void reset() {
        setPosition(new CameraPayload(CameraType.FIRST_PERSON, easeTime, easeType, position, rotation));
    }

    public static void setPosition(CameraPayload payload) {
        type = payload.preset();
        easeTime = payload.easeTime();
        easeType = payload.easeType();
        position = payload.position();
        rotation = payload.rotation();

        Minecraft mc = Minecraft.getInstance();
        var vanilla = toVanilla(type);

        if (type == CameraType.FREE) {
            vanilla = net.minecraft.client.CameraType.THIRD_PERSON_BACK;
            ((CameraDuck) mc.gameRenderer.mainCamera()).cameraCommand$makeHandlerDirty();
        }

        if (vanilla != null) {
            mc.options.setCameraType(vanilla);
        }
    }

    private static net.minecraft.client.@Nullable CameraType toVanilla(CameraType type) {
        return switch (type) {
            case FIRST_PERSON -> net.minecraft.client.CameraType.FIRST_PERSON;
            case THIRD_PERSON -> net.minecraft.client.CameraType.THIRD_PERSON_BACK;
            case THIRD_PERSON_FRONT -> net.minecraft.client.CameraType.THIRD_PERSON_FRONT;
            default -> null;
        };
    }
}