package ru.themixray.voxelclans.listener;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import ru.themixray.voxelclans.Main;
import ru.themixray.voxelclans.Utility;
import ru.themixray.voxelclans.sql.Clan;
import ru.themixray.voxelclans.sql.Member;
import ru.themixray.voxelclans.sql.SQLite;
import ru.themixray.voxelclans.sql.SQLiteUtility;

public class PlayerJoinListener implements Listener {

    @EventHandler
    private void onPlayerJoin(PlayerJoinEvent e) {
        if (!SQLiteUtility.members.containsKey(e.getPlayer().getName())) {
            SQLite.execute("INSERT INTO clan_members (" +
                    "id, " +
                    "name, " +
                    "role, " +
                    "joined_at, " +
                    "last_clans, " +
                    "clan, " +
                    "kills_enemy, " +
                    "death_enemy, " +
                    "kills_noclan, " +
                    "death_noclan, " +
                    "kills_neutral, " +
                    "death_neutral) " +
                    "VALUES (" +
                    "'" + e.getPlayer().getUniqueId() + "', " +
                    "'" + e.getPlayer().getName() + "', " +
                    "'null', " +
                    "'null', " +
                    "'', " +
                    "'null', " +
                    "'0', " +
                    "'0', " +
                    "'0', " +
                    "'0', " +
                    "'0', " +
                    "'0'" +
                    ")");

//            resultSet.getString("name"),
//            resultSet.getString("role"),
//            resultSet.getString("joined_at"),
//            resultSet.getString("last_clans"),
//            resultSet.getString("clan"),
//            resultSet.getString("kills_enemy"),
//            resultSet.getString("death_enemy"),
//            resultSet.getString("kills_neutral"),
//            resultSet.getString("death_neutral"),
//            resultSet.getString("kills_noclan"),
//            resultSet.getString("death_noclan")

            SQLiteUtility.members.put(e.getPlayer().getName(), new String[] {
                    e.getPlayer().getName(),
                    "null",
                    "null",
                    "",
                    "null",
                    "0",
                    "0",
                    "0",
                    "0",
                    "0",
                    "0"
            });
        }

//        FileConfiguration config = Main.getInstance().getConfig();
//        if (!config.getBoolean("welcome-message.allow")) {
//            return;
//        }
//        Player p = e.getPlayer();
//        String clanName = Member.getClan(p.getName());
//        if (clanName == null) return;
//        String message = Clan.getMessage(clanName);
//        if (message == null)  return;
//        if (message.isEmpty()) return;
//        message = message.replace("&", "§");
//        if (config.getBoolean("welcome-message.placeholders")) {
//            message = PlaceholderAPI.setPlaceholders(p, message);
//        }
//        p.sendMessage(message);
    }

}
