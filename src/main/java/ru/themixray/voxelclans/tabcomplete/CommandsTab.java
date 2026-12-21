package ru.themixray.voxelclans.tabcomplete;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.themixray.voxelclans.sql.Clan;
import ru.themixray.voxelclans.sql.Member;
import ru.themixray.voxelclans.sql.SQLiteUtility;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static ru.themixray.voxelclans.sql.SQLiteUtility.members;

public class CommandsTab implements TabCompleter {
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        try {
            if (sender instanceof Player player) {
                String member = player.getName();
                String clan = Member.getClan(member);

                if (clan != null) {
                    if (args.length == 1) {
                        List<String> completions = new ArrayList<>();

                        if (Member.hasPerm(member, "ally.add")) completions.add("ally add");
                        if (Member.hasPerm(member, "ally.remove")) completions.add("ally remove");
                        if (Member.hasPerm(member, "bank.balance")) completions.add("bank balance");
                        if (Member.hasPerm(member, "bank.deposit")) completions.add("bank deposit");
                        if (Member.hasPerm(member, "bank.withdraw")) completions.add("bank withdraw");
                        if (Member.hasPerm(member, "bb.add")) completions.add("bb add");
                        if (Member.hasPerm(member, "bb.clear")) completions.add("bb clear");
                        if (Member.hasPerm(member, "chat")) completions.add("chat");
                        if (Member.hasPerm(member, "coords")) completions.add("coords");
                        if (Member.hasPerm(member, "description"))
                            completions.addAll(List.of("description", "setdescription"));
                        if (Member.hasPerm(member, "fee.set")) completions.addAll(List.of("setfee", "fee set"));
                        if (Member.hasPerm(member, "invite")) completions.add("invite");
                        if (Member.hasPerm(member, "kick")) completions.add("kick");
                        if (Member.hasPerm(member, "modtag"))
                            completions.addAll(List.of("modtag", "settag", "setmodtag"));
                        if (Member.hasPerm(member, "rival.add")) completions.add("rival add");
                        if (Member.hasPerm(member, "rival.remove")) completions.add("rival remove");
                        if (Member.hasPerm(member, "setbanner")) completions.add("setbanner");
                        if (Member.hasPerm(member, "stats")) completions.add("stats");
                        if (Clan.getLeader(clan).equals(member)) completions.add("giverank");

                        return completions;
                    }

                    if (args.length == 2) {
                        List<String> completions = new ArrayList<>();

                        if (args[0].equals("coords") && Member.hasPerm(member, "coords"))
                            completions.addAll(Member.getMembers(clan));
                        if (args[0].equals("invite") && Member.hasPerm(member, "invite")) completions.addAll(
                                player.getWorld().getPlayers().stream()
                                        .map(Player::getName)
                                        .filter(o -> !Objects.equals(Member.getClan(o), clan))
                                        .toList());
                        if (args[0].equals("kick") && Member.hasPerm(member, "kick"))
                            completions.addAll(Member.getMembers(clan));
                        if (args[0].equals("stats") && Member.hasPerm(member, "stats"))
                            completions.addAll(Member.getMembers(clan));
                        if (args[0].equals("giverank") && Clan.getLeader(clan).equals(member))
                            completions.addAll(Member.getMembers(clan));

                        return completions;
                    }

                    if (args.length == 3) {
                        List<String> completions = new ArrayList<>();

                        if (args[0].equals("ally") && args[1].equals("add") && Member.hasPerm(member, "ally.add"))
                            completions.addAll(SQLiteUtility.clans.keySet().stream().filter(o -> !o.equals(clan)).toList());
                        if (args[0].equals("ally") && args[1].equals("remove") && Member.hasPerm(member, "ally.remove"))
                            completions.addAll(Clan.getAllies(clan));
                        if (args[0].equals("rival") && args[1].equals("add") && Member.hasPerm(member, "rival.add"))
                            completions.addAll(SQLiteUtility.clans.keySet().stream().filter(o -> !o.equals(clan)).toList());
                        if (args[0].equals("rival") && args[1].equals("remove") && Member.hasPerm(member, "rival.remove"))
                            completions.addAll(Clan.getEnemies(clan));
                        if (args[0].equals("giverank") && Clan.getLeader(clan).equals(member))
                            completions.addAll(SQLiteUtility.getClanRanks(clan));

                        return completions;
                    }
                }
            }
        } catch (Throwable ignored) {

        }

        return List.of();
    }

}
