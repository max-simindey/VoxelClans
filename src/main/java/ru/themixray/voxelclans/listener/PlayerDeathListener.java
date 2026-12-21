package ru.themixray.voxelclans.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import ru.themixray.voxelclans.Utility;
import ru.themixray.voxelclans.sql.*;
import ru.themixray.voxelclans.sql.*;

import java.util.Objects;

public class PlayerDeathListener implements Listener {

    private static final String PREFIX = Utility.config("prefix");

    @EventHandler
    private void onPlayerDeath(PlayerDeathEvent event) {
        if (event.getEntity().getKiller() == null) {
            return;
        }
        String userClan = Member.getClan(event.getEntity().getName());
        String killerClan = Member.getClan(event.getEntity().getKiller().getName());
        if (Objects.equals(userClan, killerClan) && userClan != null) {
            return;
        }

        if (killerClan == null) {
            SQLiteUtility.members.get(event.getEntity().getName())[10] =
                    String.valueOf(Integer.valueOf(SQLiteUtility.members.get(event.getEntity().getName())[10]) + 1);
            SQLite.execute("UPDATE clan_members SET death_noclan='" + SQLiteUtility.members
                    .get(event.getEntity().getName())[10] + "' WHERE name='" + event.getEntity().getName() + "'");
        } else if (userClan != null && Clan.getEnemies(userClan).contains(killerClan)) {
            SQLiteUtility.members.get(event.getEntity().getName())[6] =
                    String.valueOf(Integer.valueOf(SQLiteUtility.members.get(event.getEntity().getName())[6]) + 1);
            SQLite.execute("UPDATE clan_members SET death_enemy='" + SQLiteUtility.members
                    .get(event.getEntity().getName())[6] + "' WHERE name='" + event.getEntity().getName() + "'");
        } else {
            SQLiteUtility.members.get(event.getEntity().getName())[8] =
                    String.valueOf(Integer.valueOf(SQLiteUtility.members.get(event.getEntity().getName())[8]) + 1);
            SQLite.execute("UPDATE clan_members SET death_neutral='" + SQLiteUtility.members
                    .get(event.getEntity().getName())[8] + "' WHERE name='" + event.getEntity().getName() + "'");
        }

        if (userClan == null) {
            SQLiteUtility.members.get(event.getEntity().getKiller().getName())[9] =
                    String.valueOf(Integer.valueOf(SQLiteUtility.members.get(event.getEntity().getKiller().getName())[9]) + 1);
            SQLite.execute("UPDATE clan_members SET kills_noclan='" + SQLiteUtility.members
                    .get(event.getEntity().getKiller().getName())[9] + "' WHERE name='" + event.getEntity().getKiller().getName() + "'");
        } else if (killerClan != null && Clan.getEnemies(killerClan).contains(userClan)) {
            SQLiteUtility.members.get(event.getEntity().getKiller().getName())[5] =
                    String.valueOf(Integer.valueOf(SQLiteUtility.members.get(event.getEntity().getKiller().getName())[5]) + 1);
            SQLite.execute("UPDATE clan_members SET kills_enemy='" + SQLiteUtility.members
                    .get(event.getEntity().getKiller().getName())[5] + "' WHERE name='" + event.getEntity().getKiller().getName() + "'");
        } else {
            SQLiteUtility.members.get(event.getEntity().getKiller().getName())[7] =
                    String.valueOf(Integer.valueOf(SQLiteUtility.members.get(event.getEntity().getKiller().getName())[7]) + 1);
            SQLite.execute("UPDATE clan_members SET kills_neutral='" + SQLiteUtility.members
                    .get(event.getEntity().getName())[7] + "' WHERE name='" + event.getEntity().getKiller().getName() + "'");
        }

//        event.getEntity().getPlayer().sendMessage(String.format(Utility.hex(PREFIX + Utility.lang(event.getEntity(),"events.kill.msg")), "-" + Integer.valueOf(Utility.config("kill_member"))));
//        event.getEntity().getKiller().getPlayer().sendMessage(String.format(Utility.hex(PREFIX + Utility.lang(event.getEntity(),"events.kill.msg")), "+" + Integer.valueOf(Utility.config("kill_member"))));
    }
}
