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
 * /tpa komutu — İki alt komutu vardır:
 *
 *   /tpa <oyuncu>   → Oyuncuya ışınlanmak için istek gönderir.
 *   /tpa accept     → Bekleyen TPA isteğini kabul eder.
 *   /tpa deny       → Bekleyen TPA isteğini reddeder.
 */
public class TPACommand implements CommandExecutor {

    private final TPAPlugin plugin;
    private final TPAManager tpaManager;

    public TPACommand(TPAPlugin plugin, TPAManager tpaManager) {
        this.plugin     = plugin;
        this.tpaManager = tpaManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Bu komut sadece oyuncular tarafından kullanılabilir.");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(color("&cKullanım: /tpa <oyuncu> | /tpa accept | /tpa deny"));
            return true;
        }

        String sub = args[0].toLowerCase();

        // ── /tpa accept ──────────────────────────────────────────────────────
        if (sub.equals("accept")) {
            tpaManager.acceptRequest(player);
            return true;
        }

        // ── /tpa deny ────────────────────────────────────────────────────────
        if (sub.equals("deny")) {
            tpaManager.denyRequest(player);
            return true;
        }

        // ── /tpa <oyuncu> ────────────────────────────────────────────────────
        if (!player.hasPermission("tpaplugin.tpa")) {
            player.sendMessage(color("&cBu komutu kullanma izniniz yok."));
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null || !target.isOnline()) {
            player.sendMessage(color("&cOyuncu bulunamadı veya çevrimiçi değil: &e" + args[0]));
            return true;
        }

        tpaManager.sendRequest(player, target, TPARequest.Type.TPA);
        return true;
    }

    private String color(String msg) {
        return ChatColor.translateAlternateColorCodes('&', msg);
    }
}
