package ru.themixray.voxelclans.command.request;

import org.bukkit.Bukkit;
import ru.themixray.voxelclans.Utility;
import ru.themixray.voxelclans.sql.Clan;
import ru.themixray.voxelclans.sql.Member;
import ru.themixray.voxelclans.sql.SQLite;
import ru.themixray.voxelclans.sql.SQLiteUtility;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

public class RivalRequest {
    public static HashMap<String, String> request = new HashMap();

    public static void addRequest(String clanName, String leader) {
        request.put(leader, Clan.getUID(clanName));
    }

    public static void acceptRequest(String player) {
        String clan_1 = Clan.getClanNameUID(RivalRequest.request.get(player));
        String clan_2 = Member.getClan(player);

        boolean remove = Clan.getEnemies(clan_1).contains(clan_2);

        {
            List<String> enemies = new ArrayList<>(Clan.getEnemies(clan_1));
            if (!remove) enemies.add(clan_2);
            else enemies.remove(clan_2);
            Clan.setEnemies(clan_1, enemies);
        }

        {
            List<String> enemies = new ArrayList<>(Clan.getEnemies(clan_2));
            if (!remove) enemies.add(clan_1);
            else enemies.remove(clan_1);
            Clan.setEnemies(clan_2, enemies);
        }

        Bukkit.broadcastMessage(Utility.hex(Utility.lang(Bukkit.getPlayer(player), "rival_"+(remove ? "remove" : "add")).replace("{clan_1}", clan_1).replace("{clan_2}", clan_2)));

        request.remove(player);
    }

    public static void denyRequest(String player) {
        request.remove(player);
    }
}