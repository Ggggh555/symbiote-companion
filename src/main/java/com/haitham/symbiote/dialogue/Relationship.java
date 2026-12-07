package com.haitham.symbiote.dialogue;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/**
 * Per-player memory of the symbiote: a trust value (-100 .. 100), how many times
 * the player fed it, and named flags set by dialogue effects (for example "fed",
 * "bonded", "threatened"). Stored in the player's Forge persistent data, so it
 * survives death, dimension changes and world reloads.
 */
public final class Relationship {

    public static final String ROOT = "symbiote";
    private static final String TRUST = "trust";
    private static final String FEEDS = "feeds";
    private static final String TALKS = "talks";

    private final CompoundTag data;

    private Relationship(CompoundTag data) {
        this.data = data;
    }

    public static Relationship get(Player player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(ROOT)) {
            persistent.put(ROOT, new CompoundTag());
        }
        return new Relationship(persistent.getCompound(ROOT));
    }

    public int getTrust() {
        return this.data.getInt(TRUST);
    }

    public void setTrust(int value) {
        this.data.putInt(TRUST, Mth.clamp(value, -100, 100));
    }

    public void addTrust(int delta) {
        this.setTrust(this.getTrust() + delta);
    }

    public int getFeedCount() {
        return this.data.getInt(FEEDS);
    }

    public void addFeed(int amount) {
        this.data.putInt(FEEDS, Math.max(0, this.getFeedCount() + amount));
    }

    public int getTalkCount() {
        return this.data.getInt(TALKS);
    }

    public void addTalk() {
        this.data.putInt(TALKS, this.getTalkCount() + 1);
    }

    public boolean hasFlag(String flag) {
        return this.data.getBoolean(flag);
    }

    public void setFlag(String flag, boolean value) {
        this.data.putBoolean(flag, value);
    }
}
