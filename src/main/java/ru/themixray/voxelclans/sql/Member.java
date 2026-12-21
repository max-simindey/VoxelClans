package ru.themixray.voxelclans.sql;

import org.bukkit.Bukkit;

import java.util.*;

public class Member {

    public static <K, V> Set<K> getKeys(Map<K, V> map, V value) {
        Set<K> keys = new HashSet<>();
        for (Map.Entry<K, V> entry: map.entrySet()) {
            if (value.equals(entry.getValue())) {
                keys.add(entry.getKey());
            }
        }
        return keys;
    }
    public static Integer getCount(String clanName){
        Integer count = getKeys(SQLiteUtility.member_clan, clanName).size();
        return count;
    }
    public static Integer getOnlineCount(String clanName){
        ArrayList<String> mem = getMembers(clanName);
        int count = 0;
        for (int i = 0; i < mem.size(); i++) {
            if (Bukkit.getOfflinePlayer(mem.get(i)).isOnline()) {
                count++;
            }
        }
        return count;
    }
    public static ArrayList<String> getMembers(String clanName) {
       ArrayList<String> getmembers = new ArrayList<>(getKeys(SQLiteUtility.member_clan, clanName));
       return getmembers;
    }
    public static String getRank(String memberName) {
        return SQLiteUtility.members.get(memberName)[1];
    }
    public static Boolean[] getRankPerms(String member) {
        return SQLiteUtility.getMemberRank(member);
    }
    public static String getRankName(String member) {
        return SQLiteUtility.getMemberRankName(member);
    }
    public static boolean hasPerm(String member_name, String pretty_name) {
        return hasPerm(member_name, SQLiteUtility.RANK_PRETTY_PERMISSIONS.indexOf(pretty_name));
    }
    public static boolean hasPerm(String member_name, int perm_index) {
        return getRankPerms(member_name)[perm_index];
    }
    public static int getRankPriority(String member_name) {
        return (int) Arrays.stream(getRankPerms(member_name)).filter(o -> o).count();
    }
    public static boolean hasClan(String clanName, String player) {
        if (SQLiteUtility.member_clan.get(player) != null) {
            if (SQLiteUtility.member_clan.get(player).equalsIgnoreCase(clanName)) {
                return true;
            }
        }
        return false;
    }
//        resultSet.getString("name"),
//                resultSet.getString("role"),
//                resultSet.getString("joined_at"),
//                resultSet.getString("last_clans"),
//                resultSet.getString("clan"),
//                resultSet.getString("kills_enemy"),
//                resultSet.getString("death_enemy"),
//                resultSet.getString("kills_neutral"),
//                resultSet.getString("death_neutral"),
//                resultSet.getString("kills_noclan"),
//                resultSet.getString("death_noclan")
    public static String getJoinedAt(String memberName) {
        return SQLiteUtility.members.get(memberName)[2];
    }
    public static List<String> getLastClans(String memberName) {
        return List.of(SQLiteUtility.members.get(memberName)[3].split(" "));
    }
    public static int getKillsEnemy(String MEMBERName) {
        return Integer.valueOf(SQLiteUtility.members.get(MEMBERName)[5]);
    }
    public static int getDeathsEnemy(String MEMBERName) {
        return Integer.valueOf(SQLiteUtility.members.get(MEMBERName)[6]);
    }
    public static int getKillsNeutral(String MEMBERName) {
        return Integer.valueOf(SQLiteUtility.members.get(MEMBERName)[7]);
    }
    public static int getDeathsNeutral(String MEMBERName) {
        return Integer.valueOf(SQLiteUtility.members.get(MEMBERName)[8]);
    }
    public static int getKillsNoclan(String MEMBERName) {
        return Integer.valueOf(SQLiteUtility.members.get(MEMBERName)[9]);
    }
    public static int getDeathsNoclan(String MEMBERName) {
        return Integer.valueOf(SQLiteUtility.members.get(MEMBERName)[10]);
    }
    public static int getKills(String MEMBERName) {
        return getKillsEnemy(MEMBERName) + getKillsNeutral(MEMBERName) + getKillsNoclan(MEMBERName);
    }
    public static int getDeaths(String MEMBERName) {
        return getDeathsEnemy(MEMBERName) + getDeathsNeutral(MEMBERName) + getDeathsNoclan(MEMBERName);
    }
    public static int getKDR(String MEMBERName) {
        int kills = getKills(MEMBERName);
        int deaths = getDeaths(MEMBERName);

        if (kills > 0 && deaths == 0) {
            return 100;
        } else if (kills == 0 && deaths == 0) {
            return 0;
        } else {
            return kills/deaths;
        }
    }
    public static String getRating(String MEMBERName) {
        return SQLiteUtility.members.get(MEMBERName)[6];
    }
    public static String getClan(String MEMBERName) {
        String clan = SQLiteUtility.member_clan.get(MEMBERName);
        return clan == null || clan.equals("null") ? null : clan;
    }
}
