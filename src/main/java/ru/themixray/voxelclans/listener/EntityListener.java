package ru.themixray.voxelclans.listener;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.projectiles.ProjectileSource;
import ru.leymooo.antirelog.event.PvpPreStartEvent;
import ru.themixray.voxelclans.sql.Clan;
import ru.themixray.voxelclans.sql.Member;

import java.util.Objects;

public class EntityListener implements Listener {

    @EventHandler
    private void onLingeringPotion(PvpPreStartEvent event) {

        Player damager = event.getAttacker();
        Player damaged = event.getDefender();

        String clanName = Member.getClan(damager.getName());
        if (clanName == null) return;
        if (!Objects.equals(clanName, Member.getClan(damaged.getName())) &&
                !Clan.getAllies(clanName).contains(Member.getClan(damaged.getName()))) return;
        event.setCancelled(true);
    }

    @EventHandler
    private void onLingeringPotion(PotionSplashEvent event) {

        Entity damager = event.getPotion();
        Entity damaged = event.getEntity();

        if (!(damaged instanceof Player)) return;
        Projectile projectile = (Projectile) damager;
        ProjectileSource shooter = projectile.getShooter();
        if (!(shooter instanceof Player)) return;
        damager = (Entity) shooter;

        String clanName = Member.getClan(damager.getName());
        if (clanName == null) return;
        if (!Objects.equals(clanName, Member.getClan(damaged.getName())) &&
                !Clan.getAllies(clanName).contains(Member.getClan(damaged.getName()))) return;
        event.setCancelled(true);
    }

    @EventHandler
    private void onEntityDamagedByEntityEvent(EntityDamageByEntityEvent event) {

        Entity damager = event.getDamager();
        Entity damaged = event.getEntity();

        if (!(damaged instanceof Player)) return;
        if (!(damager instanceof Player) && !(damager instanceof Projectile)) return;
        if (damager instanceof  Projectile) {
            Projectile projectile = (Projectile) damager;
            ProjectileSource shooter = projectile.getShooter();
            if (!(shooter instanceof Player)) return;
            damager = (Entity) shooter;
        }

        String clanName = Member.getClan(damager.getName());
        if (clanName == null) return;
        if (!Objects.equals(clanName, Member.getClan(damaged.getName())) && !Clan.getAllies(clanName).contains(Member.getClan(damaged.getName()))) return;
        event.setCancelled(true);
    }

    @EventHandler
    private void onEntityCombustByEntityEvent(EntityCombustByEntityEvent event) {

        Entity combusted = event.getEntity();
        Entity combuster = event.getCombuster();

        if (!(combusted instanceof Player) || !(combuster instanceof Player)) return;

        String clanName = Member.getClan(combusted.getName());
        if (clanName == null) return;
        if (!Objects.equals(clanName, Member.getClan(combuster.getName())) && !Clan.getAllies(clanName).contains(Member.getClan(combuster.getName()))) return;
        event.setCancelled(true);

    }


}
