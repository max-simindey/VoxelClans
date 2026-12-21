package ru.themixray.voxelclans.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import ru.themixray.voxelclans.sql.Clan;
import ru.themixray.voxelclans.sql.Member;

import static ru.themixray.voxelclans.Utility.translateHexCodes;

public class ChatListener implements Listener {

    @EventHandler
    public void onAsyncChat(AsyncPlayerChatEvent event) {
        String clan = Member.getClan(event.getPlayer().getName());

        if (clan != null) {
            if (event.getMessage().startsWith(".")) {
                event.setCancelled(true);
                Clan.chat(clan, event.getPlayer().getName(), event.getMessage().substring(1));
                return;
            }
            event.setFormat(translateHexCodes("&f["+Clan.getTag(clan)+"&f] "+event.getFormat()));
        }
    }
}
