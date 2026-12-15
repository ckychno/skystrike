package com.skystrike;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class ModEntities {
    private static final Identifier SHAHED_ID = Identifier.of(SkyStrike.MOD_ID, "shahed");

    public static final EntityType<DroneEntity> SHAHED = Registry.register(
            Registries.ENTITY_TYPE,
            SHAHED_ID,
            EntityType.Builder.<DroneEntity>create(DroneEntity::new, SpawnGroup.MISC)
                    .dimensions(2.0f, 0.8f)
                    .maxTrackingRange(20)
                    .trackingTickInterval(1)
                    .build(RegistryKey.of(RegistryKeys.ENTITY_TYPE, SHAHED_ID)));

    public static void init() {}
}
