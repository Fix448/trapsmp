package io.github.fix448.trapsmp.items;

import com.mojang.authlib.GameProfile;
import eu.pb4.playerdata.api.PlayerDataApi;
import eu.pb4.polymer.core.api.item.PolymerItem;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;

import java.util.UUID;

public class SoulGemItem extends Item implements PolymerItem {
    public SoulGemItem(Properties properties) {
        super(properties);
    }

    @Override
    public Item getPolymerItem(ItemStack itemStack, PacketContext packetContext) {
        return Items.ECHO_SHARD;
    }

    public static ItemStack setSoul(ItemStack itemStack, UUID uuid, String name) {
        CompoundTag tag = itemStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putString("soul", uuid.toString());
        tag.putString("soul_name", name);
        itemStack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return itemStack;
    }

    public static NameAndId getSoul(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (tag.contains("soul") && tag.contains("soul_name")) {
            String uuid = tag.getString("soul").orElse(null);
            String name = tag.getString("soul_name").orElse(null);
            if (uuid != null && name != null) {
                return new NameAndId(new GameProfile(UUID.fromString(uuid), name));
            }
        }
        return null;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand interactionHand) {
        ItemStack stack = player.getItemInHand(interactionHand);
        MinecraftServer server = player.level().getServer();
        NameAndId nameAndId = getSoul(stack);
        if (!(nameAndId == null)) {
            assert server != null;
            if (server.getPlayerList().getBans().isBanned(nameAndId)) {
                server.getPlayerList().getBans().remove(nameAndId);
            }
            else {
                ServerPlayer victim = server.getPlayerList().getPlayer(nameAndId.id());
                if (victim instanceof ServerPlayer serverVictim) {
                    serverVictim.setGameMode(GameType.SURVIVAL);
                }
            }
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(Component.literal(nameAndId.name() + " is now revived").withStyle(ChatFormatting.GREEN));
            }
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }
}
