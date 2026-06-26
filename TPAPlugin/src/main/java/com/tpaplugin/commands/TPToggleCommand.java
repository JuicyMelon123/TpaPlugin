package com.tpaplugin.commands;

import com.tpaplugin.TPAPlugin;
import com.tpaplugin.managers.TPAManager;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /tp enable | /tp disable komutu
 *
 *   /tp enable   → TPA isteklerini etkinleştirir (varsayılan durum).
 *   /tp disable  → TPA isteklerini devre dışı bırakır. Kimse sana istek gönderemez.
 */
public class TPToggleCommand implements CommandExecutor {

    private final TPAPlugin plugin;
    private final TPAManager tpaManager;

    public TPToggleCommand(TPAPlugin plugin, TPAManager tpaManager) {
        this.plugin     = plugin;
        this.tpaManager = tpaManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Bu komut sadece oyuncular tarafından kullanılabilir.");
            return true;
        }

        if (!player.hasPermission("tpaplugin.toggle")) {
            player.sendMessage(color("&cBu komutu kullanma izniniz yok."));
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(color("&cKullanım: /tp enable &7veya &c/tp disable"));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "enable" -> tpaManager.enableTPA(player);
            case "disable" -> tpaManager.disableTPA(player);
            default -> player.sendMessage(color("&cGeçersiz seçenek. Kullanım: /tp enable | /tp disable"));
        }

        return true;
    }

    private String color(String msg) {
        return ChatColor.translateAlternateColorCodes('&', msg);
    }
}
