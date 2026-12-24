package midvightmirage.payload.network;

import midvightmirage.payload.util.enums.CameraType;
import midvightmirage.payload.util.enums.Easing;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public record CameraPayload(
        CameraType preset,
        @Nullable Float easeTime, @Nullable Easing easeType,
        @Nullable Vec3 position, @Nullable Vec2 rotation
) implements CustomPacketPayload {
    public static final Type<CameraPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("payload", "camera"));
    public static final StreamCodec<FriendlyByteBuf, CameraPayload> CODEC =
            CustomPacketPayload.codec(CameraPayload::write, CameraPayload::new);

    private CameraPayload(FriendlyByteBuf buf) {
        this(
                CameraType.values()[buf.readVarInt()],
                buf.readNullable(FriendlyByteBuf::readFloat),
                buf.readNullable(b -> Easing.values()[b.readVarInt()]),
                buf.readNullable(b -> new Vec3(b.readDouble(), b.readDouble(), b.readDouble())),
                buf.readNullable(b -> new Vec2(b.readFloat(), b.readFloat()))
        );
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeVarInt(preset.ordinal());
        buf.writeNullable(easeTime, FriendlyByteBuf::writeFloat);
        buf.writeNullable(easeType, (b, v) -> b.writeVarInt(v.ordinal()));
        buf.writeNullable(position, (b, v) -> {
            b.writeDouble(v.x);
            b.writeDouble(v.y);
            b.writeDouble(v.z);
        });
        buf.writeNullable(rotation, (b, v) -> {
            b.writeFloat(v.x);
            b.writeFloat(v.y);
        });
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() { return TYPE; }
}
