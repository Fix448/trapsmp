package io.github.fix448.trapsmp.hearts;

import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.api.Placeholders;
import eu.pb4.placeholders.api.parsers.NodeParser;
import eu.pb4.playerdata.api.PlayerDataApi;
import io.github.fix448.trapsmp.Main;
import io.github.fix448.trapsmp.config.ConfigManager;
import io.github.fix448.trapsmp.items.ItemManager;
import io.github.fix448.trapsmp.items.SoulGemItem;
import io.github.fix448.trapsmp.stats.StatsDataManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.UserBanList;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.GameType;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class HeartsManager {
    public static final Identifier heartsLostID = Identifier.fromNamespaceAndPath(Main.MOD_ID, "hearts_lost");
    public static final Identifier combatCountID = Identifier.fromNamespaceAndPath(Main.MOD_ID, "combat_count");
    public static final Identifier revivedID = Identifier.fromNamespaceAndPath(Main.MOD_ID, "revived");
    public static void initEvents () {
        ServerPlayerEvents.JOIN.register(serverPlayer -> {
            IntTag hearts = PlayerDataApi.getGlobalDataFor(serverPlayer, heartsLostID, IntTag.TYPE);
            IntTag combatCount = PlayerDataApi.getGlobalDataFor(serverPlayer, combatCountID, IntTag.TYPE);
            ByteTag revived = PlayerDataApi.getGlobalDataFor(serverPlayer, revivedID, ByteTag.TYPE);
            if (hearts == null) {
                PlayerDataApi.setGlobalDataFor(serverPlayer, heartsLostID, IntTag.valueOf(0));
                Main.LOGGER.info("Created new Player Data for {}", serverPlayer.getDisplayName().getString());
            }
            if (combatCount == null) {
                PlayerDataApi.setGlobalDataFor(serverPlayer, combatCountID, IntTag.valueOf(0));
            }
            if (revived == null) {
                PlayerDataApi.setGlobalDataFor(serverPlayer, revivedID, ByteTag.valueOf(false));
            }
        });
        AtomicInteger ticks = new AtomicInteger();
        ServerTickEvents.END_SERVER_TICK.register(minecraftServer -> {
            List<ServerPlayer> players = minecraftServer.getPlayerList().getPlayers();
            for (ServerPlayer player : players) {
                if (!(player.gameMode() == GameType.SPECTATOR)) {
                    IntTag hearts_lost = PlayerDataApi.getGlobalDataFor(player, heartsLostID, IntTag.TYPE);
                    IntTag combatCount = PlayerDataApi.getGlobalDataFor(player, combatCountID, IntTag.TYPE);
                    assert hearts_lost != null;
                    StringBuilder builder = new StringBuilder();
                    int hearts = ConfigManager.config.hearts - hearts_lost.intValue();
                    builder.append("\uE000".repeat(hearts));
                    builder.append("\uE001".repeat(hearts_lost.intValue()));
                    assert combatCount != null;
                    if (combatCount.intValue() > 0) {
                        if (ticks.get() >= 20) {
                            PlayerDataApi.setGlobalDataFor(player, combatCountID, IntTag.valueOf(combatCount.intValue() - 1));
                            ticks.set(0);
                        }
                        builder.append("   Combat: ");
                        builder.append(combatCount.intValue());
                        builder.append("s");
                    }
                    player.sendSystemMessage(Component.literal(builder.toString()), true);
                }
            }
            ticks.getAndIncrement();
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register( (entity, source, amount) ->  {
            if (entity instanceof ServerPlayer victim) {
                if (source.getEntity() instanceof ServerPlayer attacker) {
                    resetCombatCooldown(victim);
                    resetCombatCooldown(attacker);
                    if (!ConfigManager.config.pvpOn) {
                        // Knockback manuell anwenden
                        victim.knockback(
                                0.4,
                                attacker.getX() - victim.getX(),
                                attacker.getZ() - victim.getZ()
                        );
                        victim.connection.send(
                                new ClientboundSetEntityMotionPacket(victim.getId(), victim.getDeltaMovement())
                        );
                        return false;
                    }
                }
            }
            return true;
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((livingEntity, damageSource) -> {
            if (livingEntity instanceof ServerPlayer player) {
                IntTag combat = PlayerDataApi.getGlobalDataFor(player, combatCountID, IntTag.TYPE);
                if (ConfigManager.config.banOnCombat) {
                    assert combat != null;
                    if (!(combat.intValue() > 0)) {
                        return;
                    }
                }
                IntTag hearts_lost = PlayerDataApi.getGlobalDataFor(player, heartsLostID, IntTag.TYPE);
                ByteTag revived = PlayerDataApi.getGlobalDataFor(player, revivedID, ByteTag.TYPE);
                PlayerDataApi.setGlobalDataFor(player, combatCountID, IntTag.valueOf(0));
                assert hearts_lost != null;
                if (hearts_lost.intValue() + 1 >= ConfigManager.config.hearts) {
                    if (ConfigManager.config.spectatorOnDie) {
                        player.setGameMode(GameType.SPECTATOR);
                    }
                    else {
                        UserBanList bans = player.level().getServer().getPlayerList().getBans();
                        bans.add(new UserBanListEntry(new NameAndId(player.getGameProfile())));
                        player.connection.disconnect(Main.parser.parseComponent("You have lost all your hearts. <red>You're out</red>", ParserContext.of()));
                    }
                    assert revived != null;
                    if (revived.asBoolean().isPresent() && !revived.asBoolean().get()) {
                        BlockPos diePos = player.getOnPos();
                        ItemStack stack = new ItemStack(ItemManager.SOUL_GEM_ITEM);
                        SoulGemItem.setSoul(stack, player.getUUID(), player.getName().getString());
                        stack.set(DataComponents.LORE, new ItemLore(List.of(Main.parser.parseComponent("Bound to <gold>" + player.getName().getString() + "</gold>", ParserContext.of()))));
                        ItemEntity entity = new ItemEntity(player.level(), diePos.getX(), diePos.getY(), diePos.getZ(), stack);
                        player.level().addFreshEntity(entity);
                    }
                    PlayerDataApi.setGlobalDataFor(player, revivedID, ByteTag.valueOf(true));
                    StatsDataManager.sendHeartLostMessage(player, true);
                }
                else {
                    PlayerDataApi.setGlobalDataFor(player, heartsLostID, IntTag.valueOf(hearts_lost.intValue() + 1));
                    StatsDataManager.sendHeartLostMessage(player, false);
                }
            }
        });
    }

    private static void resetCombatCooldown (ServerPlayer player) {
        PlayerDataApi.setGlobalDataFor(player, combatCountID, IntTag.valueOf(ConfigManager.config.combatCooldown));
    }
}
