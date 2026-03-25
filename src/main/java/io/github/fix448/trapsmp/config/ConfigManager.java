package io.github.fix448.trapsmp.config;

import com.moandjiezana.toml.Toml;
import com.moandjiezana.toml.TomlWriter;
import io.github.fix448.trapsmp.Main;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.IOException;

public class ConfigManager {
    static File configFile = FabricLoader.getInstance().getConfigDir().resolve("trapsmp.toml").toFile();
    public static Config config = new Config();

    public static void load() {
        if (configFile.exists()) {
            config = new Toml().read(configFile).to(Config.class);
        }
    }
    public static void save() {
        try {
            new TomlWriter().write(config, configFile);
        } catch (IOException e) {
            Main.LOGGER.error(e.getMessage());
        }
    }
}
