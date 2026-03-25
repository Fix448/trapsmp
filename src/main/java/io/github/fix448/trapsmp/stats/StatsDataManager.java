package io.github.fix448.trapsmp.stats;

import eu.pb4.playerdata.api.PlayerDataApi;
import io.github.fix448.trapsmp.Main;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public class StatsDataManager {
    public static final Identifier attackerID = Identifier.fromNamespaceAndPath(Main.MOD_ID, "attacker");
    public static final Identifier killID = Identifier.fromNamespaceAndPath(Main.MOD_ID, "kills");
    public static void init () {
        ServerPlayerEvents.JOIN.register(serverPlayer -> {
            StringTag attacker = PlayerDataApi.getGlobalDataFor(serverPlayer, attackerID, StringTag.TYPE);
            IntTag kills = PlayerDataApi.getGlobalDataFor(serverPlayer, killID, IntTag.TYPE);
            if (attacker == null) {
                PlayerDataApi.setGlobalDataFor(serverPlayer, attackerID, StringTag.valueOf(""));
            }
            if (kills == null) {
                PlayerDataApi.setGlobalDataFor(serverPlayer, killID, IntTag.valueOf(0));
            }
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, damageSource, amount) ->  {
            if (entity instanceof ServerPlayer victim && damageSource.getEntity() instanceof ServerPlayer attacker) {
                PlayerDataApi.setGlobalDataFor(victim, attackerID, StringTag.valueOf(attacker.getName().getString()));
            }
            return true;
        });
    }
    public static void sendHeartLostMessage(ServerPlayer victim, boolean out) {
        StringTag playerName = PlayerDataApi.getGlobalDataFor(victim, attackerID, StringTag.TYPE);
        if (!(playerName == null) && !playerName.value().isEmpty()) {
            ServerPlayer player = victim.level().getServer().getPlayerList().getPlayer(playerName.value());
            assert player != null;
            Component basic = Component.literal(victim.getName().getString() + " was killed by " + player.getName().getString()).withStyle(ChatFormatting.RED);
            if (out) {
                Component m = basic.copy().append(Component.literal(" and is out").withStyle(ChatFormatting.RED));
                victim.level().getServer().getPlayerList().broadcastSystemMessage(m, false);
            }
            else {
                Component m = basic.copy().append(Component.literal(" and lost one heart").withStyle(ChatFormatting.RED));
                victim.level().getServer().getPlayerList().broadcastSystemMessage(m, false);
            }
            IntTag kills = PlayerDataApi.getGlobalDataFor(player, killID, IntTag.TYPE);
            assert kills != null;
            PlayerDataApi.setGlobalDataFor(player, killID, IntTag.valueOf(kills.intValue() + 1));
        }
    }
}
