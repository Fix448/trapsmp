package io.github.fix448.trapsmp.commands;

import com.mojang.brigadier.context.CommandContext;
import eu.pb4.playerdata.api.PlayerDataApi;
import io.github.fix448.trapsmp.stats.StatsDataManager;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.IntTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class TrapStatsCommand {
    public static void init() {
        CommandRegistrationCallback.EVENT.register((commandDispatcher, commandBuildContext, commandSelection) -> {
            commandDispatcher.register(Commands.literal("trapstats")
                    .executes(TrapStatsCommand::sendStats)
            );
        });
    }

    private static int sendStats(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        Component spacer = Component.literal("-".repeat(20)).withStyle(ChatFormatting.GOLD);
        assert player != null;
        IntTag kills = PlayerDataApi.getGlobalDataFor(player, StatsDataManager.killID, IntTag.TYPE);
        assert kills != null;
        Component killsText = Component.literal("Your Kills: " + kills.intValue()).withStyle(ChatFormatting.GREEN);
        player.sendSystemMessage(spacer, false);
        player.sendSystemMessage(killsText, false);
        player.sendSystemMessage(spacer, false);
        return 1;
    }
}
