package ru.themixray.voxelclans.sql;

import ru.themixray.voxelclans.Main;
import ru.themixray.voxelclans.Utility;

import java.io.IOException;
import java.sql.*;
import java.util.Arrays;
import java.util.Objects;

public class SQLite {
    public static Connection connection = null;
    public static ResultSet resultSet = null;

    public static void connect() {
        try {
            if (!Main.getInstance().getDataFolder().mkdirs())
                Main.getInstance().getDataFolder().mkdirs();

            String defaultPVP = Main.getInstance().getConfig().getString("default-pvp");
            if (Utility.config("data.type").equalsIgnoreCase("SQLITE")) {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection("jdbc:sqlite:" +
                        Main.getInstance().getDataFolder().getAbsolutePath() + "/clans.db");
            }
            else if (Utility.config("data.type").equalsIgnoreCase("MYSQL")) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection("jdbc:mysql://" +
                        Utility.config("data.host") + "/" +
                        Utility.config("data.database"),
                        Utility.config("data.username"),
                        Utility.config("data.password"));
            } else {
                Utility.error("Database type not found");
                return;
            }
            execute("CREATE TABLE IF NOT EXISTS `clan_list` (" +
                    "`id` varchar(255) NOT NULL," +
                    "`name` varchar(255) NOT NULL," +
                    "`leader` varchar(255) NOT NULL," +
                    "`cash` varchar(255) NOT NULL," +
                    "`rating` varchar(255) NOT NULL," +
                    "`type` varchar(255) NOT NULL," +
                    "`tax` varchar(255) NOT NULL," +
                    "`status` varchar(255) NOT NULL," +
                    "`social` varchar(255) NOT NULL," +
                    "`verification` varchar(255) NOT NULL," +
                    "`max_player` varchar(255) NOT NULL," +
                    "`message` varchar(255) NOT NULL," +
                    "`world` varchar(255) NOT NULL," +
                    "`x` varchar(255) NOT NULL," +
                    "`y` varchar(255) NOT NULL," +
                    "`z` varchar(255) NOT NULL," +
                    "`xcur` varchar(255) NOT NULL," +
                    "`ycur` varchar(255) NOT NULL," +
                    "`date` varchar(255) NOT NULL," +
                    "`uid` varchar(255) NOT NULL," +
                    "`creator` varchar(255) NOT NULL," +
                    "`allies` varchar(255) NOT NULL," +
                    "`enemies` varchar(255) NOT NULL," +
                    "`pvp` varchar(255) NOT NULL DEFAULT " + defaultPVP  + "," +
                    "`banner` varchar NOT NULL," +
                    "`billboard` varchar NOT NULL," +
                    "`tag` varchar(255) NOT NULL," +
                    "`created_at` varchar(255) NOT NULL," +
                    "`description` varchar(255) NOT NULL," +
                    "`allow_withdraw` varchar(255) NOT NULL," +
                    "`allow_deposit` varchar(255) NOT NULL" +
                    ")");
            execute("CREATE TABLE IF NOT EXISTS `clan_members` (" +
                    "`id` varchar(255) NOT NULL ," +
                    "`name` varchar(255) NOT NULL," +
                    "`role` varchar(255) NOT NULL," +
                    "`joined_at` varchar(255) NOT NULL," +
                    "`last_clans` varchar(255) NOT NULL," +
                    "`clan` varchar(255) NOT NULL," +
                    "`kills_enemy` varchar(255) NOT NULL," +
                    "`death_enemy` varchar(255) NOT NULL," +
                    "`kills_noclan` varchar(255) NOT NULL," +
                    "`death_noclan` varchar(255) NOT NULL," +
                    "`kills_neutral` varchar(255) NOT NULL," +
                    "`death_neutral` varchar(255) NOT NULL)");
            execute("CREATE TABLE IF NOT EXISTS `clan_ranks` (" +
                    "`id` varchar(255) NOT NULL," +
                    "`clan` varchar(255) NOT NULL," +
                    "`name` varchar(255) NOT NULL," +
                    "`permissions` varchar(255) NOT NULL" +
                    ")");
            update2p1p0();
        } catch (Exception e) {
            e.printStackTrace();
            Utility.error("An error occurred while connecting to the database.");
        }
    }

    private static void update2p1p0() throws IOException {
        if (Main.getInstance().getDBVersion() < 2) {
            execute("ALTER TABLE clan_list ADD COLUMN pvp varchar(255) DEFAULT '1'");
            Main.getInstance().setDBVersion(2);
        }
    }


    public static boolean hasConnected() {
        try {
            return !connection.isClosed();
        } catch (Exception var1) {
            return false;
        }
    }
    @Deprecated
    public static void execute(String query) {
        if (!hasConnected()) {
            connect();
        }
        Utility.debug("Sended Query: " + query);
        try {
            connection.createStatement().execute(query);
        } catch (Exception e) {
            e.printStackTrace();
            Utility.debug(e.getMessage());
        }
    }

    public static void execute(String sql, String... args) {
        if (!hasConnected()) {
            connect();
        }
        PreparedStatement pstmt;
        try {
            pstmt = connection.prepareStatement(sql);
            for (int i = 0; i < args.length; i++)  {
                pstmt.setObject(i + 1, args[i]);
            }
            pstmt.execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public static ResultSet executeQuery(String query) {
        if (!hasConnected()) {
            connect();
        }
        Utility.debug("Sended Query: " + query);
        ResultSet rs = null;
        try {
            rs = connection.createStatement().executeQuery(query);
        } catch (Exception var3) {
            var3.printStackTrace();
        }
        return rs;
    }
    public static void getClans() {
        try {
            int a, b, p, d;
            try {
                resultSet = executeQuery("SELECT * FROM clan_list");
                for (a = 0; resultSet.next(); a++) {
                    String[] clan = {
                            resultSet.getString("name"),
                            resultSet.getString("leader"),
                            resultSet.getString("cash"),
                            resultSet.getString("rating"),
                            resultSet.getString("type"),
                            resultSet.getString("tax"),
                            resultSet.getString("status"),
                            resultSet.getString("social"),
                            resultSet.getString("verification"),
                            resultSet.getString("max_player"),
                            resultSet.getString("message"),
                            resultSet.getString("world"),
                            resultSet.getString("x"),
                            resultSet.getString("y"),
                            resultSet.getString("z"),
                            resultSet.getString("xcur"),
                            resultSet.getString("ycur"),
                            resultSet.getString("date"),
                            resultSet.getString("uid"),
                            resultSet.getString("creator"),
                            resultSet.getString("pvp"),
                            resultSet.getString("allies"),
                            resultSet.getString("enemies"),
                            resultSet.getString("banner"),
                            resultSet.getString("billboard"),
                            resultSet.getString("tag"),
                            resultSet.getString("created_at"),
                            resultSet.getString("description"),
                            resultSet.getString("allow_deposit"),
                            resultSet.getString("allow_withdraw"),
                    };
                    SQLiteUtility.clans.put(resultSet.getString("name"), clan);
                }
            } catch (Exception errors) {
                a = -1;
                Utility.error("getClans -> SELECT * FROM clan_list");
                errors.printStackTrace();
            }
            try {
                resultSet = executeQuery("SELECT * FROM clan_members");
                for (b = 0; resultSet.next(); b++) {
                    String[] m = {
                        resultSet.getString("name"),
                        resultSet.getString("role"),
                        resultSet.getString("joined_at"),
                        resultSet.getString("last_clans"),
                        SQLiteUtility.clans.containsKey(resultSet.getString("clan")) ? resultSet.getString("clan") : "null",
                        resultSet.getString("kills_enemy"),
                        resultSet.getString("death_enemy"),
                        resultSet.getString("kills_neutral"),
                        resultSet.getString("death_neutral"),
                        resultSet.getString("kills_noclan"),
                        resultSet.getString("death_noclan")
                    };
                    SQLiteUtility.members.put(resultSet.getString("name"), m);
                    if (!Objects.equals(m[4], "null")) {
                        SQLiteUtility.member_clan.put(resultSet.getString("name"), m[4]);
                    }
                }
            } catch (Exception errors) {
                b = -1;
                Utility.error("getClans -> SELECT * FROM clan_members");
                errors.printStackTrace();
            }
            try {
                resultSet = executeQuery("SELECT * FROM clan_ranks");
                for (p = 0; resultSet.next(); p++) {
                    SQLiteUtility.clan_ranks.put(
                        resultSet.getString("clan") + " " + resultSet.getString("name"),
                        resultSet.getString("permissions").chars().mapToObj(o -> o == '1').toArray(Boolean[]::new)
                    );
                }
            } catch (Exception errors) {
                p = -1;
                Utility.error("getClans -> SELECT * FROM clan_ranks");
                errors.printStackTrace();
            }
            Utility.debug("The clan base is loaded. (" + a + ")");
            Utility.debug("The player base is loaded. (" + b + ")");
            Utility.debug("The rank database is loaded. (" + p + ")");
        } catch (Exception e) {
            Utility.error("An error occurred while requesting clans");
            e.printStackTrace();
        }
    }

    public static void disconnect() {
        try {
            if (connection != null) {
                connection.close();
            }
        } catch (Exception var1) {
            var1.printStackTrace();
        }
    }

}
