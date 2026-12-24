package midvightmirage.payload.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public record FadePayload(float fadeIn, float hold, float fadeOut, int rgb) implements CustomPacketPayload {
    public static final Type<FadePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("payload", "fade"));
    public static final StreamCodec<FriendlyByteBuf, FadePayload> CODEC =
            CustomPacketPayload.codec(FadePayload::write, FadePayload::new);

    private FadePayload(FriendlyByteBuf buf) {
        this(buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readInt());
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeFloat(fadeIn);
        buf.writeFloat(hold);
        buf.writeFloat(fadeOut);
        buf.writeInt(rgb);
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() { return TYPE; }
}
