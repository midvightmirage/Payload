package midvightmirage.payload.util.enums;

import midvightmirage.payload.util.interfaces.IdentifierRepresentable;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
//import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public enum CameraType implements StringRepresentable, IdentifierRepresentable {
    CONTROL_SCHEME_CAMERA,
    FIRST_PERSON,
    FIXED_BOOM,
    FOLLOW_ORBIT,
    FREE,
    THIRD_PERSON,
    THIRD_PERSON_FRONT;

    //public static final List<CameraType> STANDARD = List.of(FIRST_PERSON, THIRD_PERSON, THIRD_PERSON_FRONT);

    @Override
    public @NonNull String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Stream<Identifier> getIds() {
        return Arrays.stream(values()).map(CameraType::getId);
    }

    @Override
    public Identifier getId() {
        return Identifier.withDefaultNamespace(getSerializedName());
    }

    public static @Nullable CameraType fromId(Identifier id) {
        return Arrays.stream(values()).filter(t -> t.getId().equals(id)).findFirst().orElse(null);
    }
}