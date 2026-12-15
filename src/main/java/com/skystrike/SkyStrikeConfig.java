package com.skystrike;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Config file: config/skystrike.json (created on first launch). */
public final class SkyStrikeConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static SkyStrikeConfig INSTANCE = new SkyStrikeConfig();

    /** Master switch: when false the drone does nothing. */
    public boolean enabled = true;
    /** Shows drone status in the action bar (distance to target). */
    public boolean debug = true;
    /** Explosion power (TNT = 4). */
    public float power = 7.0f;
    /** false = the explosion only damages entities, blocks stay intact. */
    public boolean destroyBlocks = true;
    /** Max distance to the target block. */
    public int maxRange = 96;
    /** How far (horizontally) behind the target the drone starts. */
    public int startDistance = 90;
    /** Cruise altitude above the target. */
    public int cruiseHeight = 45;
    /** Horizontal distance to the target at which the drone starts diving. */
    public int diveDistance = 45;
    /** Cruise speed, blocks per tick (1.0 = 20 blocks/s). */
    public double cruiseSpeed = 1.2;
    /** Dive speed, blocks per tick. */
    public double diveSpeed = 2.2;
    /** Cooldown after launch, in ticks. */
    public int cooldownTicks = 40;
    /** Smoke column lifetime in ticks. */
    public int smokeTicks = 100;

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("skystrike.json");
        try {
            if (Files.exists(file)) {
                SkyStrikeConfig c = GSON.fromJson(Files.readString(file), SkyStrikeConfig.class);
                if (c != null) INSTANCE = c;
            }
        } catch (Exception e) {
            SkyStrike.LOGGER.error("Could not read config, using defaults", e);
        }
        save();
    }

    public static void save() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("skystrike.json");
        try {
            Files.writeString(file, GSON.toJson(INSTANCE));
        } catch (IOException e) {
            SkyStrike.LOGGER.error("Could not write config", e);
        }
    }
}
