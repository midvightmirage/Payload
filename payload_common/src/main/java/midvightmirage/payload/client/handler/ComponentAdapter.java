package midvightmirage.payload.client.handler;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

import java.lang.reflect.Type;

public final class ComponentAdapter implements JsonSerializer<Component>, JsonDeserializer<Component> {
    @Override
    public JsonElement serialize(Component src, Type type, JsonSerializationContext context) {
        return ComponentSerialization.CODEC
                .encodeStart(JsonOps.INSTANCE, src)
                .getOrThrow(JsonParseException::new);
    }

    @Override
    public Component deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
        return ComponentSerialization.CODEC
                .parse(JsonOps.INSTANCE, json)
                .getOrThrow(JsonParseException::new);
    }
}