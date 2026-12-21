package ru.themixray.voxelclans.command;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import ru.themixray.voxelclans.Main;
import ru.themixray.voxelclans.GUITranslate;
import ru.themixray.voxelclans.Utility;
import ru.themixray.voxelclans.command.request.AllyRequest;
import ru.themixray.voxelclans.command.request.RivalRequest;
import ru.themixray.voxelclans.command.request.TransferRequest;
import ru.themixray.voxelclans.sql.*;
import ru.themixray.voxelclans.command.request.InviteRequest;

import java.text.SimpleDateFormat;
import java.util.*;

import static ru.themixray.voxelclans.command.ClanGUI.getItem;
import static ru.themixray.voxelclans.sql.SQLiteUtility.members;

public class ClanCommands implements CommandExecutor {
    public static String prefix = Utility.hex(Utility.config("prefix"));

    public static boolean check(CommandSender sender, String memberName, String clanName, String permission) {
        if (!Member.hasPerm(memberName, permission)) {
            sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_permission")));
            return false;
        }
        if (memberName == null || clanName == null) {
            sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_clan")));
            return false;
        }
        if (!memberName.equalsIgnoreCase(Clan.getLeader(clanName))) {
            sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_leader")));
            return false;
        }
        return true;
    }

    public static boolean checkSmall(CommandSender sender, String memberName, String clanName, String permission) {
        if (!Member.hasPerm(memberName, permission)) {
            sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_permission")));
            return false;
        }
        if (memberName == null || clanName == null) {
            sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_clan")));
            return false;
        }
        return true;
    }

    public static boolean removeEconomyCfg(Player player, String cfg) {
        Economy economy = Main.getEconomy();
        if (!Utility.config(cfg).equalsIgnoreCase("-1")) {
            EconomyResponse response = economy.withdrawPlayer(player, Integer.valueOf(Utility.config(cfg)));
            if (!response.transactionSuccess()) {
                player.sendMessage(Utility.hex(prefix + Utility.lang(player,"common_errors.no_money") + Utility.config(cfg)));
                return false;
            }
        }
        return true;
    }

    public static boolean removeEconomy(Player player, int cash) {
        Economy economy = Main.getEconomy();
        EconomyResponse response = economy.withdrawPlayer(player, cash);
        if (!response.transactionSuccess()) {
            player.sendMessage(Utility.hex(prefix + Utility.lang(player,"common_errors.no_transfer_money") + cash));
            return false;
        }
        return true;
    }

    public static boolean addEconomy(Player player, int cash) {
        Economy economy = Main.getEconomy();
        EconomyResponse response = economy.depositPlayer(player, cash);
        if (!response.transactionSuccess()) {
            player.sendMessage(Utility.hex(prefix + Utility.lang(player,"common_errors.no_transfer_money") + cash));
            return false;
        }
        return true;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_console")));
            return true;
        }

        Player player = (Player) sender;
        String[] clanInfo = null;
        String memberName = null;
        String clanName = null;
        try {
            clanInfo = SQLiteUtility.getClanByName(sender.getName());
            memberName = clanInfo[0];
            clanName = clanInfo[1];
        } catch (Exception e) {
            Utility.debug("getClanByName -> null");
        }

        if (args.length == 0) {
            ClanGUI clanGUI = new ClanGUI(player);
            clanGUI.home(player);
            clanGUI.display(Utility.lang(player, "gui.title"));
            return true;
        } else if (clanName == null && !args[0].equals("accept") && !args[0].equals("deny") && !args[0].equals("transfer_accept") && !args[0].equals("transfer_deny")) {
            sender.sendMessage(Utility.hex(prefix + "&aСоздайте или присоединитесь к клану для использования этой команды!"));
            return true;
        } else if (args[0].equals("invite")) {
            if (!checkSmall(sender, memberName, clanName, "invite")) return true;

            String user = args[1];

            if (!(args.length == 2)) {
                sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_players")));
                return true;
            } else if (!Bukkit.getOfflinePlayer(user).isOnline()) {
                sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_player_online")));
                return true;
            } else if (Member.getClan(Bukkit.getOfflinePlayer(user).getName()) == null) {
                if (InviteRequest.request.get(Bukkit.getOfflinePlayer(user).getName()) != null) {
                    if (InviteRequest.request.get(Bukkit.getOfflinePlayer(user).getName()).equalsIgnoreCase(Clan.getUID(clanName))) {
                        sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"commands.invite.message.msg1")));
                        return true;
                    }
                }
                if (Clan.getMax_player(clanName) <= Member.getCount(clanName)) {
                    sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.limit_maxplayer")));
                    return true;
                }
                if (!removeEconomyCfg(player, "invite_price")) {
                    return true;
                }
                InviteRequest.addRequest(clanName, user);
                Bukkit.getPlayer(user).sendMessage(Utility.hex(prefix + Utility.lang(sender,"commands.invite.message.msg2") + "\n" + Utility.lang(sender,"commands.invite.message.msg2-1") + "\n" + Utility.lang(sender,"commands.invite.message.msg2-2")));
                sender.sendMessage(Utility.hex(String.format(prefix + Utility.lang(sender,"commands.invite.message.msg"), user)));
            } else sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.player_clan")));
            return true;
        } else if (args[0].equals("accept")) {
            if (InviteRequest.request.get(sender.getName()) == null) {
                sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_invite")));
                return true;
            } else if (Clan.getClanNameUID(InviteRequest.request.get(sender.getName())) == null) {
                sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"commands.accept.errors.e1")));
                InviteRequest.denyRequest(sender.getName());
                return true;
            }
            if (Clan.getMax_player(Clan.getClanNameUID(InviteRequest.request.get(sender.getName()))) <= Member.getCount(Clan.getClanNameUID(InviteRequest.request.get(sender.getName())))) {
                sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.limit_maxplayer")));
                return true;
            }
            if (Member.getClan(sender.getName()) != null) {
                sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.you_player_clan")));
                return true;
            }
            InviteRequest.acceptRequest(sender.getName());
            if (Utility.configBoolean("chat_invite"))
                Clan.broadcast(Member.getClan(sender.getName()), String.format(Utility.hex(Utility.lang(sender,"commands.accept.message.msg")), sender.getName()));
            return true;
        } else if (args[0].equals("deny")) {
            if (InviteRequest.request.get(sender.getName()) == null) {
                sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_invite")));
                return true;
            }
            InviteRequest.denyRequest(sender.getName());
            sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"commands.deny.message.msg")));
            return true;
        } else if (args[0].equals("stats")) {
            if (!checkSmall(sender, memberName, clanName, "stats")) return true;

            String user = args[1];

            if (!Objects.equals(Member.getClan(user), clanName)) {
                return true;
            }

            String text = """
                    Имя: {player_name};
                    Клан: {player_clan};
                    Статус: {player_status};
                    Ранг: {player_rank};
                    KDR: {player_kdr};
                    Убийства врагов: {player_enemy_kills};
                    Убийства нейтралов: {player_neutral_kills};
                    Убийства бекслановых: {player_noclan_kills};
                    Всего убийств: {player_kills};
                    Смертей от врагов: {player_enemy_deaths};
                    Смертей от нейтралов: {player_neutral_deaths};
                    Смертей от бекслановых: {player_noclan_deaths};
                    Всего смертей: {player_deaths};
                    Дата вступления: {clan_joined_at};
                    Прошлые кланы: {last_clan_1} {last_clan_2} {last_clan_3};
                    Был онлайн: {was_online_at}""";

            text = text.replace("{player_name}", user)
                .replace("{player_clan}", Optional.ofNullable(Member.getClan(user)).orElse("Нет"))
                .replace("{player_status}", Optional.ofNullable(Member.getClan(user)).map(o -> Clan.getLeader(o).equals(user) ? "Руководитель" : "Участник").orElse("-"))
                .replace("{player_rank}", Optional.ofNullable(Member.getClan(user)).map(o -> SQLiteUtility.getMemberRankName(user)).orElse("-"))
                .replace("{clan_joined_at}", Optional.ofNullable(Member.getClan(user)).map(o -> Member.getJoinedAt(user)).orElse("-"))
                .replace("{player_kdr}", Integer.toString(Member.getKDR(user)))
                .replace("{player_kills}", Integer.toString(Member.getKills(user)))
                .replace("{player_deaths}", Integer.toString(Member.getDeaths(user)))
                .replace("{player_enemy_kills}", Integer.toString(Member.getKillsEnemy(user)))
                .replace("{player_enemy_deaths}", Integer.toString(Member.getDeathsEnemy(user)))
                .replace("{player_neutral_kills}", Integer.toString(Member.getKillsNeutral(user)))
                .replace("{player_neutral_deaths}", Integer.toString(Member.getDeathsNeutral(user)))
                .replace("{player_noclan_kills}", Integer.toString(Member.getKillsNoclan(user)))
                .replace("{player_noclan_deaths}", Integer.toString(Member.getDeathsNoclan(user)))
                .replace("{last_clan_1}", getItem(Member.getLastClans(user), 0).orElse("-"))
                .replace("{last_clan_2}", getItem(Member.getLastClans(user), 1).orElse("-"))
                .replace("{last_clan_3}", getItem(Member.getLastClans(user), 2).orElse("-"))
                .replace("{was_online_at}", new SimpleDateFormat("yyyy/MM/dd HH:mm:ss")
                        .format(new Date(Bukkit.getOfflinePlayer(user).getLastPlayed())));

            for (String s : text.split(";\n")) {
                sender.sendMessage(Utility.hex(prefix + "&a"+s));
            }

            return true;
        } else if (args[0].equals("kick")) {
            if (!checkSmall(sender, memberName, clanName, "kick")) return true;

            if (!(args.length == 2)) {
                sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_players")));
                return true;
            } else if (!Member.hasClan(clanName, Bukkit.getOfflinePlayer(args[1]).getName())) {
                sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_player_clan")));
                return true;
            }
            if (Member.getRankPriority(sender.getName()) > Member.getRankPriority(Bukkit.getOfflinePlayer(args[1]).getName())) {
                if (Utility.configBoolean("chat_kick"))
                    Clan.broadcast(clanName, String.format(Utility.hex(Utility.lang(sender,"commands.kick.message.msg")), sender.getName(), Bukkit.getOfflinePlayer(args[1]).getName()));
                Clan.kick(clanName, Bukkit.getOfflinePlayer(args[1]).getName());
            } else {
                if (sender.getName().equalsIgnoreCase(Bukkit.getOfflinePlayer(args[1]).getName())) {
                    sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_yourself")));
                } else sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"commands.kick.errors.e1")));
            }
            return true;
        } else if (args[0].equals("bb")) {
            if (args.length == 1) {
                sender.sendMessage(Utility.hex(prefix + "&aДоска объявлений: &r\n"+String.join("\n",Clan.getBillboard(clanName))));
                if (Clan.getBillboard(clanName).isEmpty()) {
                    sender.sendMessage(Utility.hex(prefix + "&rЗдесь пусто..."));
                }

                return true;
            } else {
                if (args[1].equals("add")) {
                    if (!checkSmall(sender, memberName, clanName, "bb.add")) return true;
                    String message = String.join(" ", List.of(args).subList(2, args.length));

                    if (!message.isEmpty()) {
                        List<String> billboard = new ArrayList<>(Clan.getBillboard(clanName));
                        billboard.add(SQLiteUtility.getMemberRankName(memberName) + " &7[" + Bukkit.getPlayer(memberName).getName() + "&7]: &f" + message);
                        Clan.setBillboard(clanName, billboard);
                        sender.sendMessage(Utility.hex(prefix + "&aВы добавили объявление на доску"));
                    } else sender.sendMessage(Utility.hex(prefix + "&aСообщение не может быть пустым!"));
                    return true;
                } else if (args[1].equals("clear")) {
                    if (!checkSmall(sender, memberName, clanName, "bb.clear")) return true;

                    Clan.setBillboard(clanName, new ArrayList<>());
                    sender.sendMessage(Utility.hex(prefix + "&aВсе сообщения стерты."));
                    return true;
                } else {
                    if (!checkSmall(sender, memberName, clanName, "bb.add")) return true;
                    String message = String.join(" ", List.of(args).subList(1, args.length));

                    if (!message.isEmpty()) {
                        List<String> billboard = new ArrayList<>(Clan.getBillboard(clanName));
                        billboard.add(SQLiteUtility.getMemberRankName(memberName) + " &7[" + Bukkit.getPlayer(memberName).getName() + "&7]: &f" + message);
                        Clan.setBillboard(clanName, billboard);
                        sender.sendMessage(Utility.hex(prefix + "&aВы добавили объявление на доску"));
                    } else sender.sendMessage(Utility.hex(prefix + "&aСообщение не может быть пустым!"));
                    return true;
                }
            }
        } else if (args[0].equals("bank")) {
            if (args[1].equals("deposit")) {
                if (!checkSmall(sender, memberName, clanName, "bank.deposit")) return true;
                if (!Clan.getAllowDeposit(clanName)) {
                    sender.sendMessage(Utility.hex(prefix + "&aНачисления в банк сейчас отключены"));
                    return true;
                }

                int amount;
                try {
                    amount = Integer.parseInt(args[2]);
                } catch (Exception e) {
                    sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.transfer_amount")));
                    return true;
                }

                if (!removeEconomy(player, amount)) {
                    return true;
                }
                Clan.setCash(clanName, String.valueOf(amount + Clan.getCash(clanName)));
                sender.sendMessage(String.format(Utility.hex(prefix + Utility.lang(sender,"commands.cashadd.message.msg")), String.valueOf(amount)));
                return true;
            } else if (args[1].equals("withdraw")) {
                if (!checkSmall(sender, memberName, clanName, "bank.withdraw")) return true;
                if (!Clan.getAllowWithdraw(clanName)) {
                    sender.sendMessage(Utility.hex(prefix + "&aСписания из банка сейчас отключены"));
                    return true;
                }

                int amount;
                try {
                    amount = Integer.parseInt(args[2]);
                } catch (Exception e) {
                    sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.transfer_amount")));
                    return true;
                }
                if (Clan.getCash(clanName) < amount) {
                    sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_transfer_money") + amount));
                    return true;
                }
                if (!addEconomy(player, amount)) {
                    return true;
                }
                Clan.setCash(clanName, String.valueOf(Clan.getCash(clanName) - amount));
                sender.sendMessage(String.format(Utility.hex(prefix + Utility.lang(sender,"commands.cashremove.message.msg")), String.valueOf(amount)));
                return true;
            } else if (args[1].equals("balance")) {
                if (!checkSmall(sender, memberName, clanName, "bank.balance")) return true;

                sender.sendMessage(String.format(Utility.hex(prefix + Utility.lang(sender,"commands.cashget.message.msg")), String.valueOf(Clan.getCash(clanName))));
                return true;
            }
        } else if (args[0].equals("ally")) {
            if (args[1].equals("add")) {
                if (!checkSmall(sender, memberName, clanName, "ally.add")) return true;

                String clan = args[2];

                if (Clan.getAllies(clanName).contains(clan)) {
                    sender.sendMessage(Utility.hex(prefix + "&aВаш клан уже в альянсе с данным кланом"));
                    return true;
                }

                String leader = Clan.getLeader(clan);
                Player leader_player;

                if ((leader_player = Bukkit.getPlayer(leader)) == null) {
                    sender.sendMessage(Utility.hex(prefix + "&aЛидер клана не в сети"));
                } else {
                    if (AllyRequest.request.get(leader) != null) {
                        if (AllyRequest.request.get(leader).equalsIgnoreCase(Clan.getUID(clanName))) {
                            sender.sendMessage(Utility.hex(prefix + "&aВы уже отправили запрос на альянс этому клану"));
                            return true;
                        }
                    }
                    AllyRequest.addRequest(clanName, leader);
                    leader_player.sendMessage(Utility.hex(prefix +
                            "&aВаш клан приглашен в альянс с кланом - " + clanName + "\n" +
                            "&aДля того что бы принять запрос &2/clan ally accept\n" +
                            "&aДля отклонения запроса - &2/clan ally deny"));
                    sender.sendMessage(Utility.hex(prefix + "Вы отправили запрос на альянс, клану - "+clan));
                }
                return true;
            } else if (args[1].equals("remove")) {
                if (!checkSmall(sender, memberName, clanName, "ally.remove")) return true;

                String clan = args[2];

                if (!Clan.getAllies(clanName).contains(clan)) {
                    sender.sendMessage(Utility.hex(prefix + "&aВаш клан не в альянсе с данным кланом"));
                    return true;
                }

                String leader = Clan.getLeader(clan);
                Player leader_player;

                if ((leader_player = Bukkit.getPlayer(leader)) == null) {
                    sender.sendMessage(Utility.hex(prefix + "&aЛидер клана не в сети"));
                } else {
                    if (AllyRequest.request.get(leader) != null) {
                        if (AllyRequest.request.get(leader).equalsIgnoreCase(Clan.getUID(clanName))) {
                            sender.sendMessage(Utility.hex(prefix + "&aВы уже отправили запрос на выход из альянса этому клану"));
                            return true;
                        }
                    }
                    AllyRequest.addRequest(clanName, leader);
                    leader_player.sendMessage(Utility.hex(prefix +
                            "&aКлан " + clanName + " хочет выйти из альянса с вашим кланом\n" +
                            "&aДля того что бы принять запрос &2/clan ally accept\n" +
                            "&aДля отклонения запроса - &2/clan ally deny"));
                    sender.sendMessage(Utility.hex(prefix + "Вы отправили запрос на выход из альянса, клану - "+clan));
                }
                return true;
            } else if (args[1].equals("accept")) {
                if (!checkSmall(sender, memberName, clanName, "ally.add")) return true;

                if (AllyRequest.request.get(sender.getName()) == null) {
                    sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_invite")));
                    return true;
                } else if (Clan.getClanNameUID(AllyRequest.request.get(sender.getName())) == null || Member.getClan(sender.getName()) == null) {
                    sender.sendMessage(Utility.hex(prefix + "&aДанного клана не существует"));
                    AllyRequest.denyRequest(sender.getName());
                    return true;
                }
//                if (Utility.configBoolean("chat_invite"))
//                    Clan.broadcast(Member.getClan(sender.getName()), "&aКлан "+Clan.getClanNameUID(AllyRequest.request.get(sender.getName()))+" "+(Clan.getAllies(clanName).contains(Clan.getClanNameUID(AllyRequest.request.get(sender.getName())))?"вышел из альянса":"присоединился к альянсу"));
                AllyRequest.acceptRequest(sender.getName());
                return true;
            } else if (args[1].equals("deny")) {
                if (!checkSmall(sender, memberName, clanName, "ally.remove")) return true;

                if (AllyRequest.request.get(sender.getName()) == null) {
                    sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_invite")));
                    return true;
                }
                AllyRequest.denyRequest(sender.getName());
                sender.sendMessage(Utility.hex(prefix + "&aВы отклонили запрос"));
                return true;
            }
        } else if (args[0].equals("transfer_accept")) {
            if (TransferRequest.request.get(sender.getName()) == null) {
                sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_invite")));
                return true;
            } else if (Clan.getClanNameUID(TransferRequest.request.get(sender.getName())) == null) {
                sender.sendMessage(Utility.hex(prefix + "&aДанного клана не существует"));
                TransferRequest.denyRequest(sender.getName());
                return true;
            }
            TransferRequest.acceptRequest(sender.getName());
            if (Utility.configBoolean("chat_invite"))
                Clan.broadcast(Member.getClan(sender.getName()), "&aКлан передан во владение "+sender.getName());
            return true;
        } else if (args[0].equals("transfer_deny")) {
            if (TransferRequest.request.get(sender.getName()) == null) {
                sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_invite")));
                return true;
            }
            TransferRequest.denyRequest(sender.getName());
            sender.sendMessage(Utility.hex(prefix + "&aВы отклонили запрос"));
            return true;
        } else if (args[0].equals("rival")) {
            if (args[1].equals("add")) {
                if (!checkSmall(sender, memberName, clanName, "rival.add")) return true;

                String clan = args[2];

                if (Clan.getEnemies(clanName).contains(clan)) {
                    sender.sendMessage(Utility.hex(prefix + "&aВаш клан уже в вражде с данным кланом"));
                    return true;
                }

                String leader = Clan.getLeader(clan);
                Player leader_player;

                if ((leader_player = Bukkit.getPlayer(leader)) == null) {
                    sender.sendMessage(Utility.hex(prefix + "&aЛидер клана не в сети"));
                } else {
                    if (RivalRequest.request.get(leader) != null) {
                        if (RivalRequest.request.get(leader).equalsIgnoreCase(Clan.getUID(clanName))) {
                            sender.sendMessage(Utility.hex(prefix + "&aВы уже отправили запрос на вражду этому клану"));
                            return true;
                        }
                    }
                    RivalRequest.addRequest(clanName, leader);
                    leader_player.sendMessage(Utility.hex(prefix +
                            "&aВаш клан приглашен в вражду с кланом - " + clanName + "\n" +
                            "&aДля того что бы принять запрос &2/clan rival accept\n" +
                            "&aДля отклонения запроса - &2/clan rival deny"));
                    sender.sendMessage(Utility.hex(prefix + "Вы отправили запрос на вражду, клану - "+clan));
                }
                return true;
            } else if (args[1].equals("remove")) {
                if (!checkSmall(sender, memberName, clanName, "rival.remove")) return true;

                String clan = args[2];

                if (!Clan.getEnemies(clanName).contains(clan)) {
                    sender.sendMessage(Utility.hex(prefix + "&aВаш клан не в вражде с данным кланом"));
                    return true;
                }

                String leader = Clan.getLeader(clan);
                Player leader_player;

                if ((leader_player = Bukkit.getPlayer(leader)) == null) {
                    sender.sendMessage(Utility.hex(prefix + "&aЛидер клана не в сети"));
                } else {
                    if (RivalRequest.request.get(leader) != null) {
                        if (RivalRequest.request.get(leader).equalsIgnoreCase(Clan.getUID(clanName))) {
                            sender.sendMessage(Utility.hex(prefix + "&aВы уже отправили запрос на отмену вражды этому клану"));
                            return true;
                        }
                    }
                    RivalRequest.addRequest(clanName, leader);
                    leader_player.sendMessage(Utility.hex(prefix +
                            "&aКлан " + clanName + " хочет отменить вражду с вашим кланом\n" +
                            "&aДля того что бы принять запрос &2/clan rival accept\n" +
                            "&aДля отклонения запроса - &2/clan rival deny"));
                    sender.sendMessage(Utility.hex(prefix + "Вы отправили запрос на отмену вражды, клану - "+clan));
                }
                return true;
            } else if (args[1].equals("accept")) {
                if (!checkSmall(sender, memberName, clanName, "rival.add")) return true;

                if (RivalRequest.request.get(sender.getName()) == null) {
                    sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_invite")));
                    return true;
                } else if (Clan.getClanNameUID(RivalRequest.request.get(sender.getName())) == null || Member.getClan(sender.getName()) == null) {
                    sender.sendMessage(Utility.hex(prefix + "&aДанного клана не существует"));
                    RivalRequest.denyRequest(sender.getName());
                    return true;
                }
//                if (Utility.configBoolean("chat_invite"))
//                    Clan.broadcast(Member.getClan(sender.getName()), "&aКлан "+Clan.getClanNameUID(RivalRequest.request.get(sender.getName()))+" теперь"+(Clan.getEnemies(clanName).contains(Clan.getClanNameUID(RivalRequest.request.get(sender.getName())))?" не":"")+" в вражде с вами");
                RivalRequest.acceptRequest(sender.getName());
                return true;
            } else if (args[1].equals("deny")) {
                if (!checkSmall(sender, memberName, clanName, "rival.remove")) return true;

                if (RivalRequest.request.get(sender.getName()) == null) {
                    sender.sendMessage(Utility.hex(prefix + Utility.lang(sender,"common_errors.no_invite")));
                    return true;
                }
                RivalRequest.denyRequest(sender.getName());
                sender.sendMessage(Utility.hex(prefix + "&aВы отклонили запрос"));
                return true;
            }
        } else if (args[0].equals("chat")) {
            if (!checkSmall(sender, memberName, clanName, "chat")) return true;
            String text = String.join(" ", List.of(args).subList(1, args.length));

            if (!text.isEmpty()) {
                Clan.msg(clanName, memberName, text);
            } else sender.sendMessage(Utility.hex(prefix + Utility.lang(sender, "commands.msg.errors.e1")));
            return true;
        } else if (args[0].equals("giverank")) {
            if (!Clan.getLeader(clanName).equals(player.getName())) {
                sender.sendMessage(Utility.hex(prefix + "&aВы не лидер клана"));
                return true;
            }

            String user = args[1];
            String rank = args[2];

            if (!Objects.equals(Member.getClan(user), clanName)) {
                sender.sendMessage(Utility.hex(prefix + "&aИгрок не состоит в клане"));
                return true;
            }

            if (!SQLiteUtility.getClanRanks(clanName).contains(rank)) {
                sender.sendMessage(Utility.hex(prefix + "&aТакой ранг не создан"));
                return true;
            }

            SQLiteUtility.setMemberRank(user, rank);
            sender.sendMessage(Utility.hex(prefix + "&aРанг установлен"));

            return true;
        } else if (args[0].equals("coords")) {
            if (!checkSmall(sender, memberName, clanName, "coords")) return true;
            String user = args[1];

            if (!Objects.equals(Member.getClan(user), clanName)) {
                sender.sendMessage(Utility.hex(prefix + "&aИгрок не состоит в клане"));
                return true;
            }

            Player user_player;
            if ((user_player = Bukkit.getPlayer(user)) == null) {
                sender.sendMessage(Utility.hex(prefix + "&aИгрок не в сети"));
                return true;
            }

            if (!List.of(Utility.configList("vechnomir")).contains(user_player.getWorld().getName())) {
                sender.sendMessage(Utility.hex(prefix + "&aИгрок не в вечномире"));
                return true;
            }

            sender.sendMessage(Utility.hex(prefix + "&aКоординаты "+user+": "+
                    user_player.getLocation().getBlockX()+" "+
                    user_player.getLocation().getBlockY()+" "+
                    user_player.getLocation().getBlockZ()));

            return true;
        } else if (args[0].equals("setfee") || (args[0].equals("fee") && args[1].equals("set"))) {
            if (!checkSmall(sender, memberName, clanName, "fee.set")) return true;
            int fee = Integer.parseInt(args[0].equals("setfee") ? args[1] : args[2]);

            if (fee > Utility.configInt("max_fee")) {
                sender.sendMessage(Utility.hex(prefix + "&aМаксимальный налог - "+Utility.configInt("max_fee")));
                return true;
            }

            if (fee < Utility.configInt("min_fee")) {
                sender.sendMessage(Utility.hex(prefix + "&aМинимальный налог - "+Utility.configInt("min_fee")));
                return true;
            }

            Clan.setTax(clanName, fee);
            sender.sendMessage(Utility.hex(prefix + "&aНалог установлен!"));

            return true;
        } else if (args[0].equals("setdescription") || args[0].equals("description")) {
            if (!checkSmall(sender, memberName, clanName, "description")) return true;

            ClanGUI clanGUI = new ClanGUI(player);
            clanGUI.description(player, clanName);

            return true;
        } else if (args[0].equals("setmodtag") || args[0].equals("modtag") || args[0].equals("settag")) {
            if (!checkSmall(sender, memberName, clanName, "modtag")) return true;
            String tag = args[1];

            if (tag.length() > Utility.configInt("max_tag_length")) {
                sender.sendMessage(Utility.hex(prefix + "&aМаксимальная длина тега - "+Utility.configInt("max_tag_length")));
                return true;
            }

            System.out.println("tag: "+Clan.getTag(clanName));
            if (!Clan.getTag(clanName).replaceAll("&[0-9a-fk-orA-FK-OR]", "").equals(tag.replaceAll("&[0-9a-fk-orA-FK-OR]", ""))) {
                sender.sendMessage(Utility.hex(prefix + "&aВы можете изменить только декор. тега - пример: МойТег -> ")+"&aМойТег");
                return true;
            }

            Clan.setTag(clanName, tag);
            sender.sendMessage(Utility.hex(prefix + "&aТег установлен!"));

            return true;
        } else if (args[0].equals("setbanner")) {
            if (!checkSmall(sender, memberName, clanName, "setbanner")) return true;
            ItemStack item = player.getInventory().getItemInMainHand();

            if (!(item.getItemMeta() instanceof BannerMeta)) {
                sender.sendMessage(Utility.hex(prefix + "&aВозьмите баннер в руку для установки"));
                return true;
            }

            Clan.setBanner(clanName, item);
            sender.sendMessage(Utility.hex(prefix + "&aБаннер установлен!"));

            return true;
        }

        return true;
    }


    /*
/clan – вызвать основное clan-меню. Всегда доступно всем игрокам.
/clan invite (ник) – пригласить игрока.
/clan stats (ник) - посмотреть статистику соклановца (смотри оформление слот 1; Статистику игроков из других кланов смотреть нельзя!)
/clan kick (ник) - выгнать игрока.
/clan bb – показать доску объявлений своего клана. Всегда доступно всем соклановцам.
/clan bb add (сообщение) – добавить сообщение на доску объявлений.
/clan bb clear – отчистить доску объявлений.
/clan bank deposit (сумма) – положить на счёт кланового банка определенную сумму коинов.
/clan bank withdraw (сумма) – вывести коины из вашего кланового банка.
/clan bank balance - посмотреть в чате баланс коинов клана.
/clan ally add (тэг) – добавить союзный клан (Для заключения союза необходимо согласие другого клана).
/clan ally remove (тэг) – удалить союзный клан (Для расторжения союза необходимо согласие другого клана).
/clan rival add (тэг) – добавить клан противника (Для заключения вражды необходимо согласие другого клана).
/clan rival remove (тэг) – удалить клан противника (Для расторжения вражды необходимо согласие другого клана).
/clan chat (текст) - отправить сообщение в клановый чат, которое увидят только соклановцы, находящиеся в онлайне.
Ещё в клановый чат можно отправить сообщение, если перед текстом поставить точку.
/clan coords (ник) - посмотреть координаты, измерение участника клана только в Вечномире.
/clan setfee (сумма 0-30) [алиас: fee set] - изменить размер налога, который собирается со всех соклановцев, которые находятся в клане в течение часа.
/clan setdescription [алиас: description] - изменить описание клана (через меню наковальни. Для получения результата необходимо 5 коинов и 1 уровень опыта).
/clan setmodtag (тэг) [алиас: modtag,settag] – изменить тэг клана. командой modtag вы сможете только изменить цвет и регистр, но не сами буквы в тэге
/clan setbanner – установить иконку клана (флаг с узором клана нужно держать в ведущей руке).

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
"stats", //Может посмотреть статистику соклановца.
*/
}
