package ru.themixray.voxelclans;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import ru.themixray.voxelclans.sql.Clan;
import ru.themixray.voxelclans.sql.Member;

import static ru.themixray.voxelclans.command.ClanCommands.prefix;

public class TaxCollector extends BukkitRunnable {
    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            String clan = Member.getClan(player.getName());
            if (clan != null) {
                int tax = Clan.getTax(clan);

                if (tax > 0) {
                    if (Main.getEconomy().getBalance(player) >= tax) {
                        Main.getEconomy().withdrawPlayer(player, tax);
                        Clan.setCash(clan, String.valueOf(Clan.getCash(clan) + tax));
                        player.sendMessage(Utility.hex(prefix + "&aС вас снят налог клана ("+Main.getEconomy().format(tax)+")"));
                    } else {
                        Clan.kick(clan, player.getName());
                        player.sendMessage(Utility.hex(prefix + "&aУ вас недостаточно средств для оплаты налога ("+Main.getEconomy().format(tax)+") и вы были исключены из клана"));
                    }
                }
            }
        }
    }
}
