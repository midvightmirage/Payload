package midvightmirage.payload.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import midvightmirage.payload.network.CameraClearPayload;
import midvightmirage.payload.network.CameraPayload;
import midvightmirage.payload.network.FadePayload;
import midvightmirage.payload.util.enums.CameraType;
import midvightmirage.payload.util.enums.Easing;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.*;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

import java.util.Collection;
import java.util.stream.Collectors;
// Let your IDE import FloatArgument, IntegerArgument and StringArgument

public class PayloadCommandRegistry {
    private static final SuggestionProvider<CommandSourceStack> PRESETS = SuggestionProviders.serverOnly(
            (_, _, builder) -> SuggestionContext.suggestResource(CameraType.getIds(), builder));

    private static final SuggestionProvider<CommandSourceStack> EASINGS = SuggestionProviders.serverOnly(
            (_, _, builder) -> SuggestionContext.suggest(Easing.getNameList(), builder));

    public static void register(
            CommandDispatcher<CommandSourceStack> dispatcher,
            CommandBuildContext ctx,
            Commands.CommandSelection selection
    ) {
        dispatcher.register(Commands.literal("camera")
                .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_MODERATOR)))
                .then(Commands.argument("players", EntityArgument.players())
                        .then(Commands.literal("clear")
                                .executes(c -> send(c, new CameraClearPayload())))
                        .then(Commands.literal("fade")
                                .then(color())
                                .then(Commands.literal("time")
                                        .then(Commands.argument("fadeInSeconds", FloatArgument.floatArg(0, 10))
                                                .then(Commands.argument("holdSeconds", FloatArgument.floatArg(0, 10))
                                                        .then(Commands.argument("fadeOutSeconds", FloatArgument.floatArg(0, 10))
                                                                .then(color())
                                                                .executes(PayloadCommandRegistry::fade)))))
                                .executes(PayloadCommandRegistry::fade))
                        .then(Commands.literal("set")
                                .then(Commands.argument("preset", IdentifierArgument.id())
                                        .suggests(PRESETS)
                                        .then(Commands.literal("ease")
                                                .then(Commands.argument("easeTime", FloatArgument.floatArg())
                                                        .then(Commands.argument("easeType", StringArgument.word())
                                                                .suggests(EASINGS)
                                                                .then(position())
                                                                .then(rotationOnly())
                                                                .executes(PayloadCommandRegistry::set))))
                                        .executes(PayloadCommandRegistry::set)))));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> color() {
        return Commands.literal("color")
                .then(Commands.argument("red", IntegerArgument.integer(0, 255))
                        .then(Commands.argument("green", IntegerArgument.integer(0, 255))
                                .then(Commands.argument("blue", IntegerArgument.integer(0, 255))
                                        .executes(PayloadCommandRegistry::fade))));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> position() {
        return Commands.literal("pos")
                .then(Commands.argument("position", Vec3Argument.vec3())
                        .then(rotationOnly())
                        .executes(PayloadCommandRegistry::set));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> rotationOnly() {
        return Commands.literal("rot")
                .then(Commands.argument("rotation", RotationArgument.rotation())
                        .executes(PayloadCommandRegistry::set));
    }

    private static int send(CommandContext<CommandSourceStack> c, CustomPacketPayload payload)
            throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(c, "players");
        for (ServerPlayer player : players) {
            ServerPlayNetworking.send(player, payload);
        }
        String names = players.stream().map(ServerPlayer::getPlainTextName).collect(Collectors.joining(", "));
        c.getSource().sendSuccess(
                () -> Component.literal("Sent a camera instruction to the following players: " + names), false);
        return players.size();
    }

    private static int set(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        Identifier presetId = IdentifierArgument.getId(c, "preset");
        CameraType preset = CameraType.fromId(presetId);
        if (preset == null) {
            throw new DynamicCommandExceptionType(id -> Component.literal("Unknown preset id: " + id))
                    .create(presetId);
        }

        Float easeTime = null;
        Easing easeType = null;
        Vec3 position = null;
        Vec2 rotation = null;

        if (preset == CameraType.FREE) {
            try {
                easeTime = FloatArgument.getFloat(c, "easeTime");
                easeType = Easing.fromString(StringArgument.getString(c, "easeType"));
            } catch (IllegalArgumentException ignored) {}
            try {
                position = Vec3Argument.getVec3(c, "position");
            } catch (IllegalArgumentException ignored) {}
            try {
                rotation = RotationArgument.getRotation(c, "rotation").getRotation(c.getSource());
            } catch (IllegalArgumentException ignored) {}
        }

        return send(c, new CameraPayload(preset, easeTime, easeType, position, rotation));
    }

    private static int fade(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        float fadeIn = 0.5f, hold = 1f, fadeOut = 0.5f;
        try {
            fadeIn = FloatArgument.getFloat(c, "fadeInSeconds");
            hold = FloatArgument.getFloat(c, "holdSeconds");
            fadeOut = FloatArgument.getFloat(c, "fadeOutSeconds");
        } catch (IllegalArgumentException ignored) {}

        int rgb = 0;
        try {
            rgb = IntegerArgument.getInteger(c, "red") << 16
                    | IntegerArgument.getInteger(c, "green") << 8
                    | IntegerArgument.getInteger(c, "blue");
        } catch (IllegalArgumentException ignored) {}

        return send(c, new FadePayload(fadeIn, hold, fadeOut, rgb));
    }
}