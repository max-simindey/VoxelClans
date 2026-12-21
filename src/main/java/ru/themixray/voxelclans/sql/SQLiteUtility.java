package ru.themixray.voxelclans.sql;

import org.bukkit.configuration.file.YamlConfiguration;
import ru.themixray.voxelclans.Main;
import ru.themixray.voxelclans.Utility;
import ru.themixray.voxelclans.command.request.InviteRequest;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static java.util.Arrays.stream;

public class SQLiteUtility {
    public static HashMap<String, String[]> clans = new HashMap();
    public static HashMap<String, String[]> members = new HashMap<>();
    public static HashMap<String, String> member_clan = new HashMap<>();
    public static HashMap<String, Boolean[]> clan_ranks = new HashMap<>();

    public static String[] getClanByName(String player) {
        String[] q = {members.get(player)[0], member_clan.get(player)};
        Utility.debug("getClanByName -> memberName: " + q[0] + " clanName: " + q[1]);
        return q;
    }
    public static void create(String clan, String leader) {
        String uid;
        YamlConfiguration config = (YamlConfiguration) Main.getInstance().getConfig();
        if (Clan.createUID() != null) {
            uid = Clan.createUID();
        } else return;
        String created_at = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss").format(new Date());
        String[] c = {
                clan,
                leader,
                Utility.config("cash"),
                Utility.config("rating"),
                Utility.config("type"),
                Utility.config("tax"),
                "&7╰(*´︶`*)╯&c♡",
                "null",
                String.valueOf(Utility.configBoolean("verification")),
                Utility.config("max_player"),
                "null",
                "null",
                String.valueOf(0.0),
                String.valueOf(0.0),
                String.valueOf(0.0),
                String.valueOf(0.0F),
                String.valueOf(0.0F),
                created_at,
                uid,
                leader,
                config.getString("default-pvp"),
                "",
                "",
                "null",
                "",
                clan,
                created_at,
                "&7╰(*´︶`*)╯&c♡",
                "1",
                "1"
        };
        clans.put(clan, c);

        members.get(leader)[1] = "+";
        members.get(leader)[2] = created_at;
        members.get(leader)[3] = clan + " " + members.get(leader)[3];
        members.get(leader)[4] = clan;
        SQLite.execute("UPDATE clan_members SET " +
                "clan = '"+clan+"', " +
                "role = '+', " +
                "joined_at = '"+created_at+"', " +
                "last_clans = '"+members.get(leader)[3]+"' "+
                "WHERE name = '"+leader+"'");;
        member_clan.put(leader, clan);

        SQLite.execute("INSERT INTO clan_list (" +
                "id, name, leader, cash, rating, type, tax, status, social, verification, max_player, message, world, " +
                "x, y, z, xcur, ycur, date, uid, creator, pvp, enemies, allies,banner, billboard, tag, created_at, description, " +
                "allow_withdraw, allow_deposit) VALUES (" +
                "'" + uid + "', '" + clan + "', '" + leader + "', " +
                "'" + Utility.config("cash") + "', '" + Utility.config("rating") + "', " +
                "'" + Utility.config("type") + "', '" + Utility.configInt("init_fee") + "', " +
                "'" + "&7╰(*´︶`*)╯&c♡" + "', 'null', '" + Utility.configBoolean("verification") + "', " +
                "'" + Utility.config("max_player") + "', 'null', 'null', " +
                "'0', '0', '0', '0', '0', " +
                "'" + created_at + "', '" + uid + "', '" + leader + "', " +
                "'" + config.getInt("default-pvp") + "', '', " +
                "'', 'null', '', '"+clan+"', '"+created_at+"', '&7╰(*´︶`*)╯&c♡', " +
                "'1', '1')");
    }
    public static void delete(String clan) {
        SQLite.execute("UPDATE clan_members SET clan = 'null' WHERE clan = '"+clan+"'");
        SQLite.execute("DELETE FROM clan_list WHERE name='" + clan + "'");
        SQLite.execute("DELETE FROM clan_ranks WHERE clan='" + clan + "'");
        new ArrayList<>(member_clan.entrySet()).stream().filter(o -> o.getValue().equals(clan)).forEach(o -> member_clan.remove(o.getKey()));
        new ArrayList<>(members.entrySet()).stream().filter(o -> o.getValue()[4].equals(clan)).forEach(o -> members.get(o.getKey())[4] = "null");
        new ArrayList<>(clan_ranks.keySet()).stream().filter(o -> o.startsWith(clan+" ")).forEach(o -> clan_ranks.remove(o));
        clans.remove(clan);
        for (String clan_name : Clan.getlistClans()) {
            List<String> allies = Clan.getAllies(clan_name);
            List<String> enemies = Clan.getEnemies(clan_name);
            allies.remove(clan);
            enemies.remove(clan);
            Clan.setAllies(clan_name, allies);
            Clan.setEnemies(clan_name, enemies);
        }
    }
    public static void update() {
        clans = new HashMap<>();
        members = new HashMap<>();
        member_clan = new HashMap<>();
        clan_ranks = new HashMap<>();
        InviteRequest.request = new HashMap<>();
        SQLite.getClans();

        Main.placeholders_config = new HashMap<>(); // Неработает, конфиг тот же
        Main.hashConfig(); // Неработает, конфиг тот же
    }

    public static List<String> RANK_PRETTY_PERMISSIONS = List.of(
        "ally.add", //Может добавлять союзников (с согласия другого клана).
        "ally.remove", //Может удалять союзников (с согласия другого клана).
        "bank.balance",// Может посмотреть баланс клана.
        "bank.deposit", //Может вносить деньги в банк клана.
        "bank.withdraw", //Может выводить деньги из банка клана.
        "bb.add", //Может добавить сообщение на доске объявлений.
        "bb.clear", //Может очистить доску объявлений.
        "chat",// Может использовать клановый чат.
        "coords", //Может посмотреть координаты, измерение участников клана только в Вечномире.
        "description", //Может изменять описание клана.
        "fee.set", //Может изменить размер налога.
        "invite", //Может приглашать кого-либо в клан.
        "kick",// Может выгнать кого-либо из клана.
        "modtag", //Может изменять тег клана.
        "rival.add", //Может добавлять врагов (с согласия другого клана).
        "rival.remove", //Может удалять врагов (с согласия другого клана).
        "setbanner", //Может устанавливать иконку клана (флаг клана нужно держать в ведущей руке).
        "stats" //Может посмотреть статистику соклановца.
        //"giverank"
    );
    public static int RANK_PERMISSIONS_LENGTH = RANK_PRETTY_PERMISSIONS.size();
    public static Boolean[] fillPerms(boolean with) {
        Boolean[] perms = new Boolean[RANK_PERMISSIONS_LENGTH];
        Arrays.fill(perms, with);
        return perms;
    }

    public static void addRank(String clan, String name, Boolean[] permissions) {
        SQLite.execute("INSERT INTO clan_ranks (" +
                "id, " +
                "clan, " +
                "name, " +
                "permissions) " +
                "VALUES (" +
                "'" + name.hashCode() + "', " +
                "'" + clan + "', " +
                "'" + name + "', " +
                "'" + stream(permissions).map(o -> o ? "1" : "0").collect(Collectors.joining()) + "')");
        clan_ranks.put(clan + " " + name, permissions);
    }
    public static void removeRank(String clan, String name) {
        SQLite.execute("DELETE FROM clan_ranks WHERE clan = ? AND name = ?", clan, name);
        clan_ranks.remove(clan+" "+name);
        members.entrySet().stream().filter(o -> o.getValue()[1].equals(name) && o.getValue()[4].equals(clan))
                .map(Map.Entry::getKey)
                .forEach(o -> setMemberRank(o, (Member.getClan(o) != null && Clan.getLeader(Member.getClan(o)).equals(o)) ? "+" : "-"));
    }
    public static Boolean[] getMemberRank(String member) {
        return getRank(members.get(member)[4], members.get(member)[1]);
    }
    public static String getMemberRankName(String member) {
        String rank = members.get(member)[1];
        if (rank.equals("+")) return "Руководитель";
        if (rank.equals("-")) return "Участник";
        return rank;
    }
    public static Boolean[] getRank(String clan, String name) {
        if (name.equals("+")) {
            return fillPerms(true);
        } else if (name.equals("-")) {
            return fillPerms(false);
        }

        return clan_ranks.get(clan+" "+name);
    }
    public static void updateRank(String clan, String name, Consumer<Boolean[]> map) {
        map.accept(clan_ranks.get(clan+" "+name));
        SQLite.execute("UPDATE clan_ranks SET permissions = ? WHERE clan = ? AND name = ?",
            stream(clan_ranks.get(clan+" "+name)).map(o -> o ? "1" : "0").collect(Collectors.joining()),
            clan, name);
    }
    public static List<String> getClanRanks(String clan) {
        return clan_ranks.keySet().stream().filter(o -> o.startsWith(clan+" ")).map(o -> o.substring(clan.length()+1)).toList();
    }
    public static void setMemberRank(String member, String rank) {
        SQLiteUtility.members.get(member)[1] = rank;
        SQLite.execute("UPDATE clan_members SET role = '"+rank+"' WHERE name = '" + member + "'");
    }
}
