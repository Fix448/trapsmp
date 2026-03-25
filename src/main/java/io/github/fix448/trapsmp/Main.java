package io.github.fix448.trapsmp;

import eu.pb4.placeholders.api.parsers.NodeParser;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import io.github.fix448.trapsmp.commands.TrapSMPCommand;
import io.github.fix448.trapsmp.commands.TrapStatsCommand;
import io.github.fix448.trapsmp.config.ConfigManager;
import io.github.fix448.trapsmp.hearts.HeartsManager;
import io.github.fix448.trapsmp.items.ItemManager;
import io.github.fix448.trapsmp.stats.StatsDataManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main implements ModInitializer {

    public static final String MOD_ID = "trapsmp";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final NodeParser parser = NodeParser.builder().quickText().simplifiedTextFormat().build();

    @Override
    public void onInitialize() {
        PolymerResourcePackUtils.addModAssets(MOD_ID);
        HeartsManager.initEvents();
        TrapSMPCommand.init();
        ItemManager.init();
        ConfigManager.load();
        StatsDataManager.init();
        TrapStatsCommand.init();
        ServerLifecycleEvents.SERVER_STOPPING.register(minecraftServer -> {
            ConfigManager.save();
        });
    }
}
