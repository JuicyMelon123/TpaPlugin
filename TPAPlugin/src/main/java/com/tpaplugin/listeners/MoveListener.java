package com.tpaplugin.listeners;

import com.tpaplugin.managers.TPAManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Oyuncu hareketi dinleyicisi.
 *
 * Işınlanma ısınması sırasında oyuncu hareket ederse ışınlanma iptal edilir.
 * Oyuncu sunucudan ayrılırsa da ısınma iptal edilir.
 */
public class MoveListener implements Listener {

    private final TPAManager tpaManager;

    public MoveListener(TPAManager tpaManager) {
        this.tpaManager = tpaManager;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        // Bu oyuncunun aktif bir ısınması yok mu? Geç.
        if (!tpaManager.hasWarmup(player.getUniqueId())) return;

        Location from = event.getFrom();
        Location to   = event.getTo();

        // Sadece gerçek pozisyon değişikliğini kontrol et (kafa dönmesi sayılmaz)
        if (to == null) return;
        if (from.getBlockX() == to.getBlockX()
                && from.getBlockY() == to.getBlockY()
                && from.getBlockZ() == to.getBlockZ()) {
            return;
        }

        // Oyuncu hareket etti → ısınmayı iptal et
        tpaManager.cancelWarmup(player.getUniqueId());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (tpaManager.hasWarmup(player.getUniqueId())) {
            tpaManager.cancelWarmup(player.getUniqueId());
        }
    }
}
