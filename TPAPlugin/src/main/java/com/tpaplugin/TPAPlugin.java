package com.tpaplugin;

import com.tpaplugin.commands.TPACommand;
import com.tpaplugin.commands.TPAHereCommand;
import com.tpaplugin.commands.TPToggleCommand;
import com.tpaplugin.listeners.MoveListener;
import com.tpaplugin.managers.TPAManager;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * TPAPlugin - Ana sınıf
 *
 * Ayarlanabilir değerler config.yml dosyasında bulunmaktadır:
 *   - tpa-cooldown-seconds      → TPA isteği gönderme cooldown süresi
 *   - teleport-warmup-seconds   → Işınlanmadan önce bekleme süresi
 *   - request-timeout-seconds   → İsteğin zaman aşımı süresi
 */
public class TPAPlugin extends JavaPlugin {

    private TPAManager tpaManager;

    @Override
    public void onEnable() {
        // config.yml dosyasını kaydet (yoksa oluştur)
        saveDefaultConfig();

        // TPA yöneticisini başlat
        tpaManager = new TPAManager(this);

        // Komutları kaydet
        getCommand("tpa").setExecutor(new TPACommand(this, tpaManager));
        getCommand("tpahere").setExecutor(new TPAHereCommand(this, tpaManager));
        getCommand("tp").setExecutor(new TPToggleCommand(this, tpaManager));

        // Hareket dinleyicisini kaydet
        getServer().getPluginManager().registerEvents(new MoveListener(tpaManager), this);

        getLogger().info("TPAPlugin etkinleştirildi!");
    }

    @Override
    public void onDisable() {
        getLogger().info("TPAPlugin devre dışı bırakıldı!");
    }

    public TPAManager getTpaManager() {
        return tpaManager;
    }
}
