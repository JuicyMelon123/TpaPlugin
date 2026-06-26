package com.tpaplugin.commands;

import com.tpaplugin.TPAPlugin;
import com.tpaplugin.managers.TPAManager;
import com.tpaplugin.models.TPARequest;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /tpahere komutu
 *
 *   /tpahere <oyuncu>  → Oyuncuyu sana ışınlamak için istek gönderir.
 *                         Oyuncu kabul ederse o sana ışınlanır.
 */
public class TPAHereCommand implements CommandExecutor {

    private final TPAPlugin plugin;
    private final TPAManager tpaManager;

    public TPAHereCommand(TPAPlugin plugin, TPAManager tpaManager) {
        this.plugin     = plugin;
        this.tpaManager = tpaManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Bu komut sadece oyuncular tarafından kullanılabilir.");
            return true;
        }

        if (!player.hasPermission("tpaplugin.tpahere")) {
            player.sendMessage(color("&cBu komutu kullanma izniniz yok."));
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(color("&cKullanım: /tpahere <oyuncu>"));
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null || !target.isOnline()) {
            player.sendMessage(color("&cOyuncu bulunamadı veya çevrimiçi değil: &e" + args[0]));
            return true;
        }

        tpaManager.sendRequest(player, target, TPARequest.Type.TPA_HERE);
        return true;
    }

    private String color(String msg) {
        return ChatColor.translateAlternateColorCodes('&', msg);
    }
}
