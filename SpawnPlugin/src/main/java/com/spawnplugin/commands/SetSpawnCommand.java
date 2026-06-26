package com.spawnplugin.commands;

import com.spawnplugin.SpawnPlugin;
import com.spawnplugin.managers.SpawnManager;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /setspawn komutu — Sadece OP oyuncular kullanabilir.
 *
 * Ayak bastığın konumu sunucunun spawn noktası olarak kaydeder.
 * Tüm oyuncular (mevcut ve yeni katılacaklar) bu spawn noktasını kullanır.
 */
public class SetSpawnCommand implements CommandExecutor {

    private final SpawnPlugin plugin;
    private final SpawnManager spawnManager;

    public SetSpawnCommand(SpawnPlugin plugin, SpawnManager spawnManager) {
        this.plugin       = plugin;
        this.spawnManager = spawnManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Konsol kontrolü
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Bu komut sadece oyuncular tarafından kullanılabilir.");
            return true;
        }

        // İzin kontrolü (plugin.yml'de default: op olarak ayarlandı)
        if (!player.hasPermission("spawnplugin.setspawn")) {
            player.sendMessage(color("&cBu komutu kullanmak için OP olman gerekiyor!"));
            return true;
        }

        // Spawn konumunu kaydet
        spawnManager.setSpawn(player.getLocation());

        player.sendMessage(color("&aSpawn noktası başarıyla ayarlandı!"));
        player.sendMessage(color("&7Konum: &eX:" + (int) player.getLocation().getX()
                + " Y:" + (int) player.getLocation().getY()
                + " Z:" + (int) player.getLocation().getZ()
                + " &7(" + player.getWorld().getName() + ")"));

        return true;
    }

    private String color(String msg) {
        return ChatColor.translateAlternateColorCodes('&', msg);
    }
}
