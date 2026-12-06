package dev.lumifox.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import dev.lumifox.entity.LumiFoxEntity;

import java.util.List;
import java.util.Comparator;

public final class LumiFoxDebugCommands {
    private static final List<String> ANIMATIONS = List.of(
            "jumpup", "walkjumpup", "sprintjumpup", "crouchjumpup",
            "jumpdown", "walkjumpdown", "sprintjumpdown", "crouchfall", "sleep");

    private LumiFoxDebugCommands() {
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("lumifox")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("anim")
                        .then(Commands.literal("stop").executes(context -> stopAnimation(context.getSource().getPlayerOrException())))
                        .then(Commands.argument("name", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(ANIMATIONS, builder))
                                .executes(context -> playAnimation(
                                        context.getSource().getPlayerOrException(),
                                        StringArgumentType.getString(context, "name"))))));
    }

    private static int playAnimation(ServerPlayer player, String name) {
        if (!ANIMATIONS.contains(name)) {
            player.sendSystemMessage(Component.literal("Неизвестная анимация. Доступно: " + String.join(", ", ANIMATIONS)));
            return 0;
        }
        LumiFoxEntity fox = findNearestFox(player);
        if (fox == null) {
            player.sendSystemMessage(Component.literal("Рядом нет LumiFox (радиус поиска — 16 блоков)."));
            return 0;
        }
        fox.triggerAnim("vixen_debug", "debug_" + name);
        player.sendSystemMessage(Component.literal("LumiFox: запущена анимация " + name + ". Для возврата к обычному поведению: /lumifox anim stop"));
        return 1;
    }

    private static int stopAnimation(ServerPlayer player) {
        LumiFoxEntity fox = findNearestFox(player);
        if (fox == null) {
            player.sendSystemMessage(Component.literal("Рядом нет LumiFox (радиус поиска — 16 блоков)."));
            return 0;
        }
        fox.triggerAnim("vixen_debug", "debug_clear");
        player.sendSystemMessage(Component.literal("Отладочная анимация остановлена."));
        return 1;
    }

    private static LumiFoxEntity findNearestFox(ServerPlayer player) {
        return player.serverLevel().getEntitiesOfClass(LumiFoxEntity.class, player.getBoundingBox().inflate(16.0D))
                .stream()
                .min(Comparator.comparingDouble(player::distanceToSqr))
                .orElse(null);
    }
}
