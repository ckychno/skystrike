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

    /** Explosion power (TNT = 4). */
    public float power = 7.0f;
    /** false = the explosion only damages entities, blocks stay intact. */
    public boolean destroyBlocks = true;
    /** Max distance to the target block. */
    public int maxRange = 128;
    /** Height the missile starts from above the target. */
    public int dropHeight = 70;
    /** Horizontal offset of the start point (diagonal dive). */
    public int dropOffset = 35;
    /** Flight speed in blocks per tick. */
    public double speed = 3.0;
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
            Files.writeString(file, GSON.toJson(INSTANCE));
        } catch (Exception e) {
            SkyStrike.LOGGER.error("Could not read/write config, using defaults", e);
        }
    }
}
