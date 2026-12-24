package midvightmirage.payload.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public record CameraClearPayload() implements CustomPacketPayload {
    public static final Type<CameraClearPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("payload", "camera_clear"));
    public static final StreamCodec<FriendlyByteBuf, CameraClearPayload> CODEC =
            StreamCodec.unit(new CameraClearPayload());

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() { return TYPE; }
}
