package ru.themixray.voxelclans.command.request;

import ru.themixray.voxelclans.sql.Clan;
import ru.themixray.voxelclans.sql.Member;
import ru.themixray.voxelclans.sql.SQLite;
import ru.themixray.voxelclans.sql.SQLiteUtility;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Objects;

public class TransferRequest {
    public static HashMap<String, String> request = new HashMap();
    public static void addRequest(String clanName, String player) {
        request.put(player, Clan.getUID(clanName));
    }
    public static void acceptRequest(String player) {
        String name = Clan.getClanNameUID(TransferRequest.request.get(player));

        String leader = Clan.getLeader(name);
        SQLiteUtility.members.get(leader)[1] = "-";
        SQLite.execute("UPDATE clan_members SET role = '-' WHERE name = '" + leader + "'");

        if (Objects.equals(Member.getClan(player), name)) {
            SQLiteUtility.members.get(player)[1] = "+";
            SQLite.execute("UPDATE clan_members SET role = '+' WHERE name = '" + player + "'");
            Clan.setLeader(name, player);
        } else {
            SQLiteUtility.member_clan.put(player, name);
            SQLiteUtility.members.get(player)[1] = "+";
            SQLiteUtility.members.get(player)[2] = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss").format(new Date());
            SQLiteUtility.members.get(player)[3] = name + " " + SQLiteUtility.members.get(player)[3];
            SQLiteUtility.members.get(player)[4] = name;
            SQLite.execute("UPDATE clan_members SET role = '+', clan = '" + name +
                    "', last_clans='" + SQLiteUtility.members.get(player)[3] +
                    "', joined_at='" + SQLiteUtility.members.get(player)[2] +
                    "' WHERE name = '" + player + "'");
            Clan.setLeader(name, player);
        }
        request.remove(player);
    }
    public static void denyRequest(String player) {
        request.remove(player);
    }
}