package ru.themixray.voxelclans.sql;

import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import ru.themixray.voxelclans.Main;
import ru.themixray.voxelclans.Utility;
import xyz.xenondevs.invui.item.builder.BannerBuilder;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class Clan {
    public static String getClanRealName(String clanName) {
      String s = SQLiteUtility.clans.get(clanName)[0];
        return s;
    }
    public static String getClanNameUID(String UID) {
        String s = "";
        ArrayList<String> clansList = getlistClans();
        for (int i = 0; i < Integer.valueOf(getCountClan()); i++) {
            if (getUID(clansList.get(i)).equalsIgnoreCase(UID)) {
                s = clansList.get(i);
                i = Integer.valueOf(getCountClan());
            }
        }
        return s;
    }
    public static void togglePVP(String clanName) {
        setPVP(clanName, !getPVP(clanName));
    }
    public static boolean getPVP(String clanName) {
        return Objects.equals(SQLiteUtility.clans.get(clanName)[20], "1");
    }
    public static boolean getAllowDeposit(String clanName) {
        return Objects.equals(SQLiteUtility.clans.get(clanName)[28], "1");
    }
    public static boolean getAllowWithdraw(String clanName) {
        return Objects.equals(SQLiteUtility.clans.get(clanName)[29], "1");
    }
    public static void setAllowDeposit(String clanName, boolean allow) {
        SQLiteUtility.clans.get(clanName)[28] = allow ? "1" : "0";
        SQLite.execute("UPDATE clan_list SET allow_deposit = ? WHERE name = ?", allow ? "1" : "0", clanName);
    }
    public static void setAllowWithdraw(String clanName, boolean allow) {
        SQLiteUtility.clans.get(clanName)[29] = allow ? "1" : "0";
        SQLite.execute("UPDATE clan_list SET allow_withdraw = ? WHERE name = ?", allow ? "1" : "0", clanName);
    }
    public static String getLeader(String clanName) {
        return SQLiteUtility.clans.get(clanName)[1];
    }
    public static String getCreatedAt(String clanName) {
        return SQLiteUtility.clans.get(clanName)[26];
    }
    public static String getDescription(String clanName) {
        return SQLiteUtility.clans.get(clanName)[27];
    }
    public static void setDescription(String clanName, String description) {
        SQLiteUtility.clans.get(clanName)[27] = description;
        SQLite.execute("UPDATE clan_list SET description = ? WHERE name = ?", description, clanName);
    }
    public static Integer getCash(String clanName) {
        return Integer.valueOf(SQLiteUtility.clans.get(clanName)[2]);
    }
    public static Integer getType(String clanName) {
        return Integer.valueOf(SQLiteUtility.clans.get(clanName)[4]);
    }
    public static Integer getTax(String clanName) {
        return Integer.valueOf(SQLiteUtility.clans.get(clanName)[5]);
    }
    public static List<String> getEnemies(String clanName) {
        if (SQLiteUtility.clans.get(clanName)[22].isEmpty()) return new ArrayList<>();
        return Arrays.stream(SQLiteUtility.clans.get(clanName)[22].split(" ")).filter(o -> !Clan.hasUID(o)).map(Clan::getClanNameUID).toList();
    }
    public static List<String> getAllies(String clanName) {
        if (SQLiteUtility.clans.get(clanName)[21].isEmpty()) return new ArrayList<>();
        return Arrays.stream(SQLiteUtility.clans.get(clanName)[21].split(" ")).filter(o -> !Clan.hasUID(o)).map(Clan::getClanNameUID).toList();
    }
    public static List<String> getBillboard(String clanName) {
        if (SQLiteUtility.clans.get(clanName)[24].isEmpty()) return List.of();
        return List.of(SQLiteUtility.clans.get(clanName)[24].split("\n"));
    }
    public static void setAllies(String clanName, List<String> lines) {
        SQLiteUtility.clans.get(clanName)[21] = String.join(" ",lines.stream().filter(Clan::hasClanName).map(Clan::getUID).toList());
        SQLite.execute("UPDATE clan_list SET allies = ? WHERE name = ?", SQLiteUtility.clans.get(clanName)[21], clanName);
    }
    public static void setEnemies(String clanName, List<String> lines) {
        SQLiteUtility.clans.get(clanName)[22] = String.join(" ",lines.stream().filter(Clan::hasClanName).map(Clan::getUID).toList());
        SQLite.execute("UPDATE clan_list SET enemies = ? WHERE name = ?", SQLiteUtility.clans.get(clanName)[22], clanName);
    }
    public static void setBillboard(String clanName, List<String> lines) {
        SQLiteUtility.clans.get(clanName)[24] = String.join("\n", lines);
        SQLite.execute("UPDATE clan_list SET billboard = ? WHERE name = ?", SQLiteUtility.clans.get(clanName)[24], clanName);
    }
    public static ItemStack getBanner(String clanName) {
        String text = SQLiteUtility.clans.get(clanName)[23];
        if (Objects.equals(text, "null")) return null;
        Integer[] parts = Arrays.stream(text.split(";")).map(Integer::parseInt).toArray(Integer[]::new);
        List<Pattern> patterns = new ArrayList<>();
        for (int i = 2; i < 2+parts[1]*2; i += 2) {
            patterns.add(new Pattern(DyeColor.values()[parts[i+1]], PatternType.values()[parts[i]]));
        }
        ItemStack item = new ItemStack(Material.values()[parts[0]]);
        BannerMeta meta = (BannerMeta) item.getItemMeta();
        meta.setPatterns(patterns);
        item.setItemMeta(meta);
        return item;
    }
    public static void setBanner(String clanName, ItemStack item) {
        BannerMeta meta = (BannerMeta) item.getItemMeta();
        List<Integer> parts = new ArrayList<>();
        parts.add(item.getType().ordinal());
        parts.add(meta.getPatterns().size());
        for (Pattern pattern : meta.getPatterns()) {
            parts.add(pattern.getPattern().ordinal());
            parts.add(pattern.getColor().ordinal());
        }
        SQLiteUtility.clans.get(clanName)[23] = parts.stream().map(String::valueOf).collect(Collectors.joining(";"));
        SQLite.execute("UPDATE clan_list SET banner = ? WHERE name = ?", SQLiteUtility.clans.get(clanName)[23], clanName);
    }
    public static void setTag(String clanName, String tag) {
        SQLiteUtility.clans.get(clanName)[25] = tag;
        SQLite.execute("UPDATE clan_list SET tag = ? WHERE name = ?", tag, clanName);
    }
    public static void setTax(String clanName, int tax) {
        SQLiteUtility.clans.get(clanName)[5] = String.valueOf(tax);
        SQLite.execute("UPDATE clan_list SET tax = ? WHERE name = ?", String.valueOf(tax), clanName);
    }
    public static String getTag(String clanName) {
        return SQLiteUtility.clans.get(clanName)[25];
    }
    public static String getStatus(String clanName) {
        return SQLiteUtility.clans.get(clanName)[6];
    }
    public static String getSocial(String clanName) {
        return SQLiteUtility.clans.get(clanName)[7];
    }
    public static boolean getVerification(String clanName) {
        return Boolean.valueOf(SQLiteUtility.clans.get(clanName)[8]);
    }
    public static Integer getMax_player(String clanName) {
        return Integer.valueOf(SQLiteUtility.clans.get(clanName)[9]);
    }
    public static String getMessage(String clanName) {
        String s = SQLiteUtility.clans.get(clanName)[10];
        if (Objects.equals(s, "null")) return "";
        return s;
    }
    public static String getWorld(String clanName) {
        String s = SQLiteUtility.clans.get(clanName)[11];
        return s;
    }
    public static Float getX(String clanName) {
        Float i = Float.valueOf(SQLiteUtility.clans.get(clanName)[12]);
        return i;
    }
    public static Float getY(String clanName) {
        Float i = Float.valueOf(SQLiteUtility.clans.get(clanName)[13]);
        return i;
    }
    public static Float getZ(String clanName) {
        Float i = Float.valueOf(SQLiteUtility.clans.get(clanName)[14]);
        return i;
    }
    public static Float getXcur(String clanName) {
        Float i = Float.valueOf(SQLiteUtility.clans.get(clanName)[15]);
        return i;
    }
    public static Float getYcur(String clanName) {
        Float i = Float.valueOf(SQLiteUtility.clans.get(clanName)[16]);
        return i;
    }
    public static Location getHome(String clanName) {
        return new Location(Bukkit.getWorld(getWorld(clanName)), getX(clanName), getY(clanName), getZ(clanName), getXcur(clanName), getYcur(clanName));
    }
    public static String getDate(String clanName) {
        String s = SQLiteUtility.clans.get(clanName)[17];
        return s;
    }

    public static String getUID(String clanName) {
        String s = SQLiteUtility.clans.get(clanName)[18];
        return s;
    }
    public static String getCreator(String clanName) {
        String s = SQLiteUtility.clans.get(clanName)[19];
        return s;
    }
    public static ArrayList<String> getlistClans() {
        ArrayList<String> listClans = new ArrayList<>();
        for(String keys: SQLiteUtility.clans.keySet()) {
            listClans.add(keys);
        }
        return listClans;
    }
    public static ArrayList<String> getlistUID() {
        ArrayList<String> listClans = getlistClans();
        ArrayList<String> listUID = new ArrayList<>();
        for(int i = 0; i < listClans.size(); i++) {
            listUID.add(getUID(listClans.get(i)));
        }
        return listUID;
    }
    public static String getCountClan() {
        return String.valueOf(getlistClans().size());
    }
    public static boolean hasHome(String clanName) {
        return getX(clanName) != 0.0 || getY(clanName) != 0.0 || getZ(clanName) != 0.0 || getXcur(clanName) != 0.0F || getYcur(clanName) != 0.0F;
    }
    public static boolean hasUID(String cUID) {
        ArrayList<String> listUID = new ArrayList<>();
        for (int i = 0; i < getlistClans().size(); i++) {
            listUID.add(getUID(getlistClans().get(i)));
        }
        for(String keys: listUID) {
            if (keys.equalsIgnoreCase(cUID)) { return false; }
        }
        return true;
    }
    public static boolean hasClanName(String clanName) {
        for(String keys: getlistClans()) {
            if (keys.toLowerCase().equalsIgnoreCase(clanName.toLowerCase())) { return true; }
        }
        return false;
    }
    public static void setMessage(String clanName, String message) {
        SQLiteUtility.clans.get(clanName)[10] = message;
        SQLite.execute("UPDATE clan_list SET message = ? WHERE name = ?", message, clanName);
    }
    public static void setSocial(String clanName, String message) {
        SQLiteUtility.clans.get(clanName)[7] = String.valueOf(message);
        SQLite.execute("UPDATE clan_list SET social = ? WHERE name = ?", message, clanName);
    }
    public static void setStatus(String clanName, String message) {
        SQLiteUtility.clans.get(clanName)[6] = message;
        SQLite.execute("UPDATE clan_list SET status = ? WHERE name = ?", message, clanName);

    }
    public static void setMax_player(String clanName, String count) {
        SQLiteUtility.clans.get(clanName)[9] = count;
        SQLite.execute("UPDATE clan_list SET max_player = ? WHERE name = ?", count, clanName);
    }
    public static void setVerification(String clanName, String bool) {
        SQLiteUtility.clans.get(clanName)[8] = bool;
        SQLite.execute("UPDATE clan_list SET verification = ? WHERE name = ?", bool, clanName);
    }
    public static void setCash (String clanName, String cash) {
        SQLiteUtility.clans.get(clanName)[2] = cash;
        SQLite.execute("UPDATE clan_list SET cash = ? WHERE name = ?", cash, clanName);

    }

    public static void setHome(String clanName, String world, double x, double y, double z, float xcur, float ycur) {
        SQLiteUtility.clans.get(clanName)[11] = world;
        SQLiteUtility.clans.get(clanName)[12] = String.valueOf(x);
        SQLiteUtility.clans.get(clanName)[13] = String.valueOf(y);
        SQLiteUtility.clans.get(clanName)[14] = String.valueOf(z);
        SQLiteUtility.clans.get(clanName)[15] = String.valueOf(xcur);
        SQLiteUtility.clans.get(clanName)[16] = String.valueOf(ycur);
        SQLite.execute("UPDATE clan_list SET world='" + world + "', x='" + x + "', y='" + y + "', z='" + z + "', xcur='" + xcur + "', ycur='" + ycur + "' WHERE name='" + clanName + "'");
    }
    public static void setType(String clanName, Integer type) {
        SQLiteUtility.clans.get(clanName)[4] = String.valueOf(type);
        CompletableFuture.runAsync(() -> SQLite.execute("UPDATE clan_list SET type = ? WHERE name = ?", String.valueOf(type), clanName));

    }
    public static void setPVP(String clanName, boolean isActive) {
        String raw = isActive ? "1" : "0";
        SQLiteUtility.clans.get(clanName)[20] = raw;
        CompletableFuture.runAsync(() -> SQLite.execute("UPDATE clan_list SET pvp = ? WHERE name = ?", raw, clanName));
    }
    public static void setLeader(String clanName, String newLeader) {
        SQLiteUtility.clans.get(clanName)[1] = newLeader;
        SQLite.execute("UPDATE clan_list SET leader='" + newLeader + "' WHERE name='" + clanName + "'");

    }
    public static void setClanName(String clanName, String newName) {
        ArrayList<String> m_c = Member.getMembers(clanName);
        for (int i = 0; i < m_c.size(); i++) {
            SQLiteUtility.members.get(m_c.get(i))[4] = newName;
            SQLiteUtility.member_clan.put(m_c.get(i), newName);
            SQLite.execute("UPDATE clan_members SET clan = ? WHERE name = ?", newName, m_c.get(i));

        }
        String finalNewName = newName;
        new ArrayList<>(SQLiteUtility.clan_ranks.keySet()).stream().filter(o -> o.startsWith(clanName+" ")).forEach(o -> {
            SQLiteUtility.clan_ranks.put(finalNewName +" "+o.substring(clanName.length()+1), SQLiteUtility.clan_ranks.get(o));
            SQLiteUtility.clan_ranks.remove(o);
            Utility.debug(finalNewName+o.substring(clanName.length()+1));
        });
        SQLite.execute("UPDATE clan_ranks SET clan = ? WHERE clan = ?", newName, clanName);
        SQLiteUtility.clans.put(newName, SQLiteUtility.clans.get(clanName));
        SQLiteUtility.clans.remove(clanName);
        SQLiteUtility.clans.get(newName)[0] = newName;
        SQLite.execute("UPDATE clan_list SET name = ? WHERE name = ?", newName, clanName);
        Clan.setTag(newName, newName);
    }
    public static String createUID() {
        if (Integer.valueOf(getCountClan()) == 9000) { return null; }
        String UID;
        Random rand = new Random();
        UID = String.valueOf(rand.nextInt(10)) +
                String.valueOf(rand.nextInt(10)) +
                String.valueOf(rand.nextInt(10)) +
                String.valueOf(rand.nextInt(10));
        if (hasUID(UID)) {
            return UID;
        } else {
            return createUID();
        }
    }
    public static void chat(String clanName, String memberName, String message) {
        String msg = "";
        for (int i = 0; i < Member.getMembers(clanName).size(); i++) {
            if (Bukkit.getOfflinePlayer(Member.getMembers(clanName).get(i)).isOnline()) {
                Bukkit.getPlayer(Member.getMembers(clanName).get(i)).sendMessage(Utility.hex("&f[&7@&f] " +
                        SQLiteUtility.getMemberRankName(memberName) + " &7[" + Bukkit.getPlayer(memberName).getName() + "&7]: &f" + message));
            }
        }
    }
    public static void msg(String clanName, String memberName, String message) {
        String msg = "";
        for (int i = 0; i < Member.getMembers(clanName).size(); i++) {
            if (Bukkit.getOfflinePlayer(Member.getMembers(clanName).get(i)).isOnline()) {
                Bukkit.getPlayer(Member.getMembers(clanName).get(i)).sendMessage(Utility.hex("&f[&4@&f] " +
                        SQLiteUtility.getMemberRankName(memberName) + " &7[" + Bukkit.getPlayer(memberName).getName() + "&7]: &a" + message));
            }
        }
    }
    public static void broadcast(String clanName, String message) {
        String msg = "";
        for (int i = 0; i < Member.getMembers(clanName).size(); i++) {
            if (Bukkit.getOfflinePlayer(Member.getMembers(clanName).get(i)).isOnline()) {
                Bukkit.getPlayer(Member.getMembers(clanName).get(i)).sendMessage(Utility.hex("&f[&c@&f]: " + message));
            }
        }
    }
    public static void kick(String clanName, String player) {
        SQLiteUtility.member_clan.remove(player);
        SQLite.execute("UPDATE clan_members SET clan = 'null' WHERE name = '"+player+"'");
    }
    public static void addrank(String player) {
        SQLiteUtility.members.get(player)[1] = String.valueOf(Integer.valueOf(SQLiteUtility.members.get(player)[1]) + 1);
        SQLite.execute("UPDATE clan_members SET role='" + SQLiteUtility.members.get(player)[1] + "' WHERE name='" + player + "'");
    }
    public static void removerank(String player) {
        SQLiteUtility.members.get(player)[1] = String.valueOf(Integer.valueOf(SQLiteUtility.members.get(player)[1]) - 1);
        SQLite.execute("UPDATE clan_members SET role='" + SQLiteUtility.members.get(player)[1] + "' WHERE name='" + player + "'");
    }

}
