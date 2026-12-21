package ru.themixray.voxelclans;

import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.YamlConfiguration;
import ru.themixray.voxelclans.command.GUITranslatePlaceholder;

import java.io.File;

public class GUITranslate {
    protected String lang;
    protected File language_file;
    protected YamlConfiguration yml;
    protected Main plugin;
    private static GUITranslate instance;



    public static void init(Main plugin) {
        instance = new GUITranslate(plugin);
    }

    public static GUITranslate getInstance() {
        return instance;
    }
    public static GUITranslatePlaceholder getTranslate(OfflinePlayer player) {
        return new GUITranslatePlaceholder(player, getInstance().lang, getInstance().yml);
    }



    protected GUITranslate(Main plugin) {
        this.lang = lang;
        this.plugin = plugin;
        this.language_file = new File(plugin.getDataFolder() +  "/gui_lang.yml");
        yml = YamlConfiguration.loadConfiguration(language_file);
    }





}
