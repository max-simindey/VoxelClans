package ru.themixray.voxelclans.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.by1337.bauction.api.event.EventShowItem;
import ru.themixray.voxelclans.sql.Clan;
import ru.themixray.voxelclans.sql.Member;

public class AuctionListener implements Listener {
    @EventHandler
    public void onShowItem(EventShowItem event) {
        String clan;
        if ((clan = Member.getClan(event.getPlayer().getName())) != null) {
            String seller_clan;
            if ((seller_clan = Member.getClan(event.getSellItem().getSellerName())) != null) {
                if (Clan.getEnemies(clan).contains(seller_clan)) {
                    event.setCancelled(true);
                }
            }
        }
    }
}
