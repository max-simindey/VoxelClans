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

public class AllyRequest {
    public static HashMap<String, String> request = new HashMap();

    public static void addRequest(String clanName, String leader) {
        request.put(leader, Clan.getUID(clanName));
    }

    public static void acceptRequest(String player) {
        String clan_1 = Clan.getClanNameUID(AllyRequest.request.get(player));
        String clan_2 = Member.getClan(player);

        boolean remove = Clan.getAllies(clan_1).contains(clan_2);

        {
            List<String> allies = new ArrayList<>(Clan.getAllies(clan_1));
            if (!remove) allies.add(clan_2);
            else allies.remove(clan_2);
            Clan.setAllies(clan_1, allies);
        }

        {
            List<String> allies = new ArrayList<>(Clan.getAllies(clan_2));
            if (!remove) allies.add(clan_1);
            else allies.remove(clan_1);
            Clan.setAllies(clan_2, allies);
        }

        Bukkit.broadcastMessage(Utility.hex(Utility.lang(Bukkit.getPlayer(player), "ally_"+(remove ? "remove" : "add")).replace("{clan_1}", clan_1).replace("{clan_2}", clan_2)));

        request.remove(player);
    }

    public static void denyRequest(String player) {
        request.remove(player);
    }
}