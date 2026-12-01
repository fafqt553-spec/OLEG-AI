package dev.oleg;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;

public final class OlegCommands {
    private OlegCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(CommandManager.literal("oleg")
                .then(CommandManager.literal("summon").executes(context -> {
                    var source = context.getSource();
                    var player = source.getPlayer();
                    var pos = player.getBlockPos().offset(player.getHorizontalFacing(), 2);
                    OlegEntities.OLEG.spawn(source.getWorld(), pos, SpawnReason.COMMAND);
                    source.sendFeedback(() -> Text.literal("§bOLEG AI §f| Олег появился рядом!"), false);
                    return 1;
                }))
                .then(CommandManager.literal("ask")
                    .then(CommandManager.argument("message", StringArgumentType.greedyString())
                        .executes(context -> {
                            OlegAiClient.ask(context.getSource().getPlayer(),
                                    StringArgumentType.getString(context, "message"));
                            return 1;
                        })))
                .then(CommandManager.literal("status").executes(context -> {
                    OlegConfig cfg = OlegConfig.get();
                    context.getSource().sendFeedback(() -> Text.literal(
                        "§bOLEG AI §7| §fЗлость: §c" + cfg.anger + "% §7| §fСледование: " +
                        (cfg.follow ? "§aвключено" : "§cвыключено") +
                        " §7| §fИИ: " + (cfg.apiKey == null || cfg.apiKey.isBlank() ? "§cне настроен" : "§aподключён")), false);
                    return 1;
                }))
                .then(CommandManager.literal("follow").executes(context -> {
                    OlegConfig.get().follow = true;
                    OlegConfig.save();
                    context.getSource().sendFeedback(() -> Text.literal("§bОлег: §fБуду держаться рядом."), false);
                    return 1;
                }))
                .then(CommandManager.literal("stay").executes(context -> {
                    OlegConfig.get().follow = false;
                    OlegConfig.save();
                    context.getSource().sendFeedback(() -> Text.literal("§bОлег: §fХорошо, останусь здесь."), false);
                    return 1;
                }))
                .then(CommandManager.literal("anger")
                    .then(CommandManager.argument("value", IntegerArgumentType.integer(0, 100))
                        .requires(source -> source.hasPermissionLevel(2))
                        .executes(context -> {
                            OlegConfig.get().anger = IntegerArgumentType.getInteger(context, "value");
                            OlegConfig.save();
                            context.getSource().sendFeedback(() -> Text.literal("§bOLEG AI §f| Уровень злости: " + OlegConfig.get().anger + "%"), true);
                            return 1;
                        })))
            )
        );
    }
}
