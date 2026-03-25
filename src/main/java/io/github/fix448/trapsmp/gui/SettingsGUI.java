package io.github.fix448.trapsmp.gui;

import eu.pb4.placeholders.api.ParserContext;
import eu.pb4.placeholders.api.parsers.NodeParser;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import eu.pb4.sgui.api.gui.SimpleGui;
import io.github.fix448.trapsmp.config.ConfigManager;
import io.github.fix448.trapsmp.items.ItemManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class SettingsGUI extends SimpleGui {
    public SettingsGUI(ServerPlayer player) {
        super(MenuType.GENERIC_9x6, player, false);
        build();
        this.open();
    }

    public void build () {
        NodeParser parser = NodeParser.builder()
                .simplifiedTextFormat()
                .quickText()
                .build();
        Component rightClickLore = parser.parseComponent("<gold>Left-Click</gold> to edit", ParserContext.of());
        this.addSlot(GuiElementBuilder.from(new ItemStack(Items.DIAMOND_SWORD))
                .setItemName(parser.parseComponent("<gold>PVP Enabled: </gold>" + ConfigManager.config.pvpOn, ParserContext.of()))
                .addLoreLine(rightClickLore)
                .setCallback((index, type1, action, gui) -> {
                    ConfigManager.config.pvpOn = !ConfigManager.config.pvpOn;
                    this.update();
                })
                .build());
        this.addSlot(GuiElementBuilder.from(new ItemStack(ItemManager.HEARTS_ITEM))
                .setItemName(parser.parseComponent("<gold>Heart Count: </gold>" + ConfigManager.config.hearts, ParserContext.of()))
                .addLoreLine(parser.parseComponent("<gold>Right-Click</gold> to decrease", ParserContext.of()))
                .addLoreLine(parser.parseComponent("<gold>Left-Click</gold> to increase", ParserContext.of()))
                .setCallback((index, type1, action, gui) -> {
                    if (type1.isRight) {
                        if (ConfigManager.config.hearts > 1) {
                            ConfigManager.config.hearts -= 1;
                        }
                    } else if (type1.isLeft) {
                        ConfigManager.config.hearts += 1;
                    }
                    this.update();
                })
                .build());
        this.addSlot(GuiElementBuilder.from(new ItemStack(Blocks.SKELETON_SKULL))
                .setItemName(parser.parseComponent("<gold>Lose Heart only if in combat:</gold> " + ConfigManager.config.banOnCombat, ParserContext.of()))
                .addLoreLine(rightClickLore)
                .setCallback((index, type1, action, gui) ->  {
                    ConfigManager.config.banOnCombat = !ConfigManager.config.banOnCombat;
                    this.update();
                })
                .build());
        this.addSlot(GuiElementBuilder.from(new ItemStack(Items.ENDER_EYE))
                .setItemName(parser.parseComponent("<gold>Set player in spectator when losing all hearts: </gold>" + ConfigManager.config.spectatorOnDie, ParserContext.of()))
                .addLoreLine(rightClickLore)
                .setCallback((index, type1, action, gui) -> {
                    ConfigManager.config.spectatorOnDie = !ConfigManager.config.spectatorOnDie;
                    this.update();
                })
                .build());
    }

    private void update () {
        int count = this.getVirtualSize();
        for (int i = 0; i<count; i++) {
            this.clearSlot(i);
        }
        build();
    }
}
