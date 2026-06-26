package com.spawnplugin.commands;

import com.spawnplugin.SpawnPlugin;
import com.spawnplugin.managers.SpawnManager;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /spawn komutu — Tüm oyuncular kullanabilir.
 *
 * Oyuncuyu 5 saniyelik bekleme süresinin ardından spawn noktasına ışınlar.
 * Bekleme süresi içinde hareket ederse ışınlanma iptal edilir.
 */
public class SpawnCommand implements CommandExecutor {

    private final SpawnPlugin plugin;
    private final SpawnManager spawnManager;

    public SpawnCommand(SpawnPlugin plugin, SpawnManager spawnManager) {
        this.plugin       = plugin;
        this.spawnManager = spawnManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Bu komut sadece oyuncular tarafından kullanılabilir.");
            return true;
        }

        if (!player.hasPermission("spawnplugin.spawn")) {
            player.sendMessage(color("&cBu komutu kullanma izniniz yok."));
            return true;
        }

        // Spawn ayarlanmış mı?
        if (!spawnManager.isSpawnSet()) {
            player.sendMessage(color("&cSpawn noktası henüz bir OP tarafından ayarlanmamış!"));
            return true;
        }

        // Işınma ısınmasını başlat
        spawnManager.startWarmup(player);
        return true;
    }

    private String color(String msg) {
        return ChatColor.translateAlternateColorCodes('&', msg);
    }
}
