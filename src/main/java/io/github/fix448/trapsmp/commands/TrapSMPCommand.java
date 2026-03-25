package io.github.fix448.trapsmp.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import eu.pb4.playerdata.api.PlayerDataApi;
import io.github.fix448.trapsmp.Main;
import io.github.fix448.trapsmp.config.ConfigManager;
import io.github.fix448.trapsmp.gui.SettingsGUI;
import io.github.fix448.trapsmp.hearts.HeartsManager;
import io.github.fix448.trapsmp.stats.StatsDataManager;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

import java.util.Objects;

public class TrapSMPCommand {
    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> {
            dispatcher.register(Commands.literal("trapsmp")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR))
                    .then(Commands.literal("settings")
                            .executes(TrapSMPCommand::settingsOpen)
                    )
                    .then(Commands.literal("dev")
                            .then(Commands.literal("sendSpecialChars")
                                    .executes(TrapSMPCommand::sendSpecialChars)
                            )
                            .then(Commands.literal("changeHeartCount")
                                    .then(Commands.argument("player", EntityArgument.player())
                                            .then(Commands.argument("count", IntegerArgumentType.integer())
                                                    .executes(TrapSMPCommand::changeHeartCount)
                                            )
                                    )
                            )
                            .then(Commands.literal("resetCombatCooldown")
                                    .then(Commands.argument("player" ,EntityArgument.player())
                                            .executes(TrapSMPCommand::resetCooldown)
                                    )
                            )
                            .then(Commands.literal("getHeartCount")
                                    .then(Commands.argument("player", EntityArgument.player())
                                            .executes(TrapSMPCommand::getHeartCount)
                                    )
                            )
                            .then(Commands.literal("resetRevived")
                                    .then(Commands.argument("player", EntityArgument.player())
                                            .executes(TrapSMPCommand::resetRevived)
                                    )
                            )
                            .then(Commands.literal("getKills")
                                    .then(Commands.argument("player", EntityArgument.player())
                                            .executes(TrapSMPCommand::getKills)
                                    )
                            )
                    )
            );
        });
    }

    private static int getKills(CommandContext<CommandSourceStack> context) {
        try {
            ServerPlayer player = EntityArgument.getPlayer(context, "player");
            IntTag kills = PlayerDataApi.getGlobalDataFor(player, StatsDataManager.killID, IntTag.TYPE);
            assert kills != null;
            Objects.requireNonNull(context.getSource().getPlayer()).sendSystemMessage(Component.literal(kills.toString()));
        } catch (CommandSyntaxException e) {
            Main.LOGGER.error(e.getMessage());
        }
        return 1;
    }

    private static int resetRevived(CommandContext<CommandSourceStack> context) {
        try {
            ServerPlayer player = EntityArgument.getPlayer(context, "player");
            PlayerDataApi.setGlobalDataFor(player, HeartsManager.revivedID, ByteTag.valueOf(false));
        } catch (CommandSyntaxException e) {
            Main.LOGGER.error(e.getMessage());
        }
        return 1;
    }

    private static int getHeartCount(CommandContext<CommandSourceStack> context) {
        try {
            ServerPlayer player = EntityArgument.getPlayer(context, "player");
            IntTag hearts_lost = PlayerDataApi.getGlobalDataFor(player, HeartsManager.heartsLostID, IntTag.TYPE);
            assert hearts_lost != null;
            context.getSource().getPlayer().sendSystemMessage(Component.literal(String.valueOf(ConfigManager.config.hearts - hearts_lost.intValue())));
        } catch (CommandSyntaxException e) {
            Objects.requireNonNull(context.getSource().getPlayer()).sendSystemMessage(Component.literal(e.getMessage()));
        }
        return 1;
    }

    private static int resetCooldown(CommandContext<CommandSourceStack> context) {
        try {
            ServerPlayer player = EntityArgument.getPlayer(context, "player");
            PlayerDataApi.setGlobalDataFor(player, HeartsManager.combatCountID, IntTag.valueOf(0));
        } catch (CommandSyntaxException e) {
            Main.LOGGER.error("{}", e.getMessage());
        }
        return 1;
    }

    private static int changeHeartCount(CommandContext<CommandSourceStack> context) {
        try {
            ServerPlayer player = EntityArgument.getPlayer(context, "player");
            int hearts = IntegerArgumentType.getInteger(context, "count");
            PlayerDataApi.setGlobalDataFor(player, HeartsManager.heartsLostID, IntTag.valueOf(ConfigManager.config.hearts - hearts));
        } catch (CommandSyntaxException e) {
            Main.LOGGER.error(e.getMessage());
        }
        return 1;
    }

    private static int sendSpecialChars(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (!(player == null)) {
            player.sendSystemMessage(Component.literal("\uE000\uE001"));
        }
        return 1;
    }

    private static int settingsOpen(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        new SettingsGUI(player);
        return 1;
    }
}
