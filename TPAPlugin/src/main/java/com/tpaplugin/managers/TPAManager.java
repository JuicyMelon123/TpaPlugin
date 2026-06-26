package com.tpaplugin.managers;

import com.tpaplugin.TPAPlugin;
import com.tpaplugin.models.TPARequest;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * TPA isteklerini, cooldown'larını, ısınma zamanlayıcılarını
 * ve TPA toggle durumlarını yöneten merkezi sınıf.
 *
 * ──────────────────────────────────────────────
 *  DEĞİŞTİRİLEBİLİR AYARLAR (config.yml'den okunur)
 * ──────────────────────────────────────────────
 *  tpa-cooldown-seconds      → İstek gönderme cooldown süresi
 *  teleport-warmup-seconds   → Işınlanmadan önce bekleme süresi
 *  request-timeout-seconds   → İsteğin otomatik iptal süresi
 */
public class TPAManager {

    private final TPAPlugin plugin;

    // ─── Config'den okunan ayarlar ───────────────────────────────────────────
    /** TPA isteği gönderme cooldown süresi (milisaniye) */
    private final long COOLDOWN_MS;

    /** Işınlanmadan önce hareketsiz bekleme süresi (saniye) */
    private final int WARMUP_SECONDS;

    /** İstek zaman aşımı süresi (milisaniye) */
    private final long REQUEST_TIMEOUT_MS;
    // ────────────────────────────────────────────────────────────────────────

    /**
     * Bekleyen TPA istekleri.
     * Anahtar: hedef oyuncunun UUID'si → en son ona gelen istek
     */
    private final Map<UUID, TPARequest> pendingRequests = new HashMap<>();

    /**
     * Cooldown takibi.
     * Anahtar: gönderen oyuncunun UUID'si → son istek gönderme zamanı (ms)
     */
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    /**
     * Işınlanma ısınma zamanlayıcıları.
     * Anahtar: ışınlanacak oyuncunun UUID'si → BukkitTask
     */
    private final Map<UUID, BukkitTask> warmupTasks = new HashMap<>();

    /**
     * Işınlanma ısınması sırasında oyuncunun konumu.
     * Hareket algılamak için kullanılır.
     */
    private final Map<UUID, Location> warmupLocations = new HashMap<>();

    /**
     * TPA devre dışı bırakılan oyuncular.
     * Bu set'teki oyuncular TPA isteği alamaz.
     */
    private final java.util.Set<UUID> tpaDisabled = new java.util.HashSet<>();

    public TPAManager(TPAPlugin plugin) {
        this.plugin = plugin;
        this.COOLDOWN_MS       = plugin.getConfig().getInt("tpa-cooldown-seconds", 15)      * 1000L;
        this.WARMUP_SECONDS    = plugin.getConfig().getInt("teleport-warmup-seconds", 5);
        this.REQUEST_TIMEOUT_MS = plugin.getConfig().getInt("request-timeout-seconds", 60)  * 1000L;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  İSTEK GÖNDERME
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Bir TPA isteği gönderir. Cooldown, toggle ve öz-istek kontrolü yapar.
     */
    public void sendRequest(Player sender, Player target, TPARequest.Type type) {

        // Kendine istek gönderme
        if (sender.getUniqueId().equals(target.getUniqueId())) {
            sender.sendMessage(color("&cKendine TPA isteği gönderemezsin!"));
            return;
        }

        // Hedef TPA'yı devre dışı bırakmış mı?
        if (tpaDisabled.contains(target.getUniqueId())) {
            sender.sendMessage(color("&c" + target.getName() + " &7şu an TPA isteklerini kapatmış."));
            return;
        }

        // Cooldown kontrolü
        if (isOnCooldown(sender)) {
            long remaining = getRemainingCooldown(sender);
            sender.sendMessage(color("&cTekrar istek göndermek için &e" + remaining + " saniye &cbeklemelisin."));
            return;
        }

        // Önceki bekleyen isteği iptal et (aynı hedefe)
        pendingRequests.remove(target.getUniqueId());

        // Yeni isteği kaydet
        TPARequest request = new TPARequest(sender, target, type);
        pendingRequests.put(target.getUniqueId(), request);
        cooldowns.put(sender.getUniqueId(), System.currentTimeMillis());

        // Zaman aşımı zamanlayıcısı
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            TPARequest current = pendingRequests.get(target.getUniqueId());
            if (current != null && current.getSenderUUID().equals(sender.getUniqueId())) {
                pendingRequests.remove(target.getUniqueId());
                if (sender.isOnline()) {
                    sender.sendMessage(color("&7TPA isteğin &e" + target.getName() + "&7'e zaman aşımına uğradı."));
                }
                if (target.isOnline()) {
                    target.sendMessage(color("&7" + sender.getName() + "&7'den gelen TPA isteği zaman aşımına uğradı."));
                }
            }
        }, REQUEST_TIMEOUT_MS / 50);

        // Gönderene bilgi mesajı
        String typeDesc = (type == TPARequest.Type.TPA)
                ? "&e" + target.getName() + "&a'ya ışınlanmak"
                : "&e" + target.getName() + "&a'yı sana ışınlamak";
        sender.sendMessage(color("&aTPA isteği gönderildi → " + typeDesc + " için."));
        sender.sendMessage(color("&7İstek &e" + (REQUEST_TIMEOUT_MS / 1000) + " saniye &7içinde kabul edilmezse iptal olur."));

        // Hedef oyuncuya tıklanabilir mesaj gönder
        sendClickableRequest(target, sender, type);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  KABUL / RET
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Hedef oyuncu isteği kabul eder.
     */
    public void acceptRequest(Player target) {
        TPARequest request = pendingRequests.remove(target.getUniqueId());
        if (request == null) {
            target.sendMessage(color("&cBekleyen bir TPA isteğin bulunmuyor."));
            return;
        }

        Player sender = Bukkit.getPlayer(request.getSenderUUID());
        if (sender == null || !sender.isOnline()) {
            target.sendMessage(color("&cİsteği gönderen oyuncu artık çevrimiçi değil."));
            return;
        }

        target.sendMessage(color("&aTPA isteği kabul edildi!"));
        sender.sendMessage(color("&a" + target.getName() + " TPA isteğini kabul etti!"));

        // Işınlanacak ve hedef oyuncuyu belirle
        Player teleportPlayer;
        Player destinationPlayer;

        if (request.getType() == TPARequest.Type.TPA) {
            // /tpa → gönderen hedefe ışınlanır
            teleportPlayer    = sender;
            destinationPlayer = target;
        } else {
            // /tpahere → hedef gönderene ışınlanır
            teleportPlayer    = target;
            destinationPlayer = sender;
        }

        startWarmup(teleportPlayer, destinationPlayer);
    }

    /**
     * Hedef oyuncu isteği reddeder.
     */
    public void denyRequest(Player target) {
        TPARequest request = pendingRequests.remove(target.getUniqueId());
        if (request == null) {
            target.sendMessage(color("&cBekleyen bir TPA isteğin bulunmuyor."));
            return;
        }

        Player sender = Bukkit.getPlayer(request.getSenderUUID());
        target.sendMessage(color("&cTPA isteği reddedildi."));
        if (sender != null && sender.isOnline()) {
            sender.sendMessage(color("&c" + target.getName() + " TPA isteğini reddetti."));
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  ISINMA (WARMUP)
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Işınlanmadan önce hareketsiz bekleme zamanlayıcısını başlatır.
     */
    private void startWarmup(Player teleportPlayer, Player destination) {
        UUID uuid = teleportPlayer.getUniqueId();

        // Önceki ısınmayı iptal et
        cancelWarmup(uuid);

        // Başlangıç konumunu kaydet
        warmupLocations.put(uuid, teleportPlayer.getLocation().clone());

        teleportPlayer.sendMessage(color("&eIşınlanma başlıyor... Hareket etme! &7(" + WARMUP_SECONDS + " saniye)"));

        BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            warmupTasks.remove(uuid);
            warmupLocations.remove(uuid);

            if (!teleportPlayer.isOnline() || !destination.isOnline()) {
                teleportPlayer.sendMessage(color("&cIşınlanma iptal edildi: hedef oyuncu çevrimiçi değil."));
                return;
            }

            teleportPlayer.teleport(destination.getLocation());
            teleportPlayer.sendMessage(color("&aIşınlandın! → &e" + destination.getName()));
            destination.sendMessage(color("&e" + teleportPlayer.getName() + " &asana ışınlandı."));

        }, WARMUP_SECONDS * 20L); // 20 tick = 1 saniye

        warmupTasks.put(uuid, task);
    }

    /**
     * Bir oyuncunun ısınma zamanlayıcısını iptal eder (hareket algılandığında).
     */
    public void cancelWarmup(UUID uuid) {
        BukkitTask task = warmupTasks.remove(uuid);
        if (task != null) {
            task.cancel();
            warmupLocations.remove(uuid);
            Player p = Bukkit.getPlayer(uuid);
            if (p != null && p.isOnline()) {
                p.sendMessage(color("&cHareket ettiğin için ışınlanma iptal edildi!"));
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  TOGGLE
    // ═══════════════════════════════════════════════════════════════════════

    public void enableTPA(Player player) {
        tpaDisabled.remove(player.getUniqueId());
        player.sendMessage(color("&aTPA istekleri &etkinleştirildi&a. Artık istek alabilirsin."));
    }

    public void disableTPA(Player player) {
        tpaDisabled.add(player.getUniqueId());
        player.sendMessage(color("&cTPA istekleri &devre dışı bırakıldı&c. Artık istek alamazsın."));
    }

    public boolean isTpaDisabled(UUID uuid) {
        return tpaDisabled.contains(uuid);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  YARDIMCI METODLAR
    // ═══════════════════════════════════════════════════════════════════════

    public boolean isOnCooldown(Player player) {
        Long last = cooldowns.get(player.getUniqueId());
        if (last == null) return false;
        return (System.currentTimeMillis() - last) < COOLDOWN_MS;
    }

    public long getRemainingCooldown(Player player) {
        Long last = cooldowns.get(player.getUniqueId());
        if (last == null) return 0;
        long remaining = COOLDOWN_MS - (System.currentTimeMillis() - last);
        return Math.max(0, (remaining + 999) / 1000); // Yukarı yuvarlama
    }

    public boolean hasWarmup(UUID uuid) {
        return warmupTasks.containsKey(uuid);
    }

    public Location getWarmupLocation(UUID uuid) {
        return warmupLocations.get(uuid);
    }

    public boolean hasPendingRequest(UUID targetUUID) {
        return pendingRequests.containsKey(targetUUID);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  TIKLANILANILIR MESAJ
    // ═══════════════════════════════════════════════════════════════════════

    /**
     * Hedef oyuncuya ✔ Kabul Et / ✘ Reddet butonlarıyla mesaj gönderir.
     */
    private void sendClickableRequest(Player target, Player sender, TPARequest.Type type) {
        String typeMsg = (type == TPARequest.Type.TPA)
                ? sender.getName() + " sana ışınlanmak istiyor."
                : sender.getName() + " seni kendine ışınlamak istiyor.";

        // Başlık
        TextComponent header = new TextComponent(
                color("\n&6[TPA İsteği] &f" + typeMsg + "\n")
        );

        // ✔ Kabul Et butonu
        TextComponent accept = new TextComponent(color("  &a[✔ Kabul Et]"));
        accept.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tpa accept"));
        accept.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                new ComponentBuilder(color("&aTPA isteğini kabul et")).create()));

        TextComponent space = new TextComponent("  ");

        // ✘ Reddet butonu
        TextComponent deny = new TextComponent(color("&c[✘ Reddet]"));
        deny.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tpa deny"));
        deny.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                new ComponentBuilder(color("&cTPA isteğini reddet")).create()));

        TextComponent newline = new TextComponent("\n");

        target.spigot().sendMessage(header, accept, space, deny, newline);
    }

    private String color(String msg) {
        return ChatColor.translateAlternateColorCodes('&', msg);
    }
}
