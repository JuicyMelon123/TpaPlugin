package com.tpaplugin.models;

import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * Bir TPA isteğini temsil eden model sınıfı.
 */
public class TPARequest {

    public enum Type {
        /** /tpa → gönderen, hedefe ışınlanmak istiyor */
        TPA,
        /** /tpahere → gönderen, hedefi kendine ışınlanmak istiyor */
        TPA_HERE
    }

    private final UUID senderUUID;
    private final String senderName;
    private final UUID targetUUID;
    private final String targetName;
    private final Type type;
    private final long createdAt;

    public TPARequest(Player sender, Player target, Type type) {
        this.senderUUID = sender.getUniqueId();
        this.senderName = sender.getName();
        this.targetUUID = target.getUniqueId();
        this.targetName = target.getName();
        this.type = type;
        this.createdAt = System.currentTimeMillis();
    }

    public UUID getSenderUUID()  { return senderUUID; }
    public String getSenderName() { return senderName; }
    public UUID getTargetUUID()  { return targetUUID; }
    public String getTargetName() { return targetName; }
    public Type getType()        { return type; }
    public long getCreatedAt()   { return createdAt; }
}
