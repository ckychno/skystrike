package com.skystrike;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class ModEntities {
    private static final Identifier MISSILE_ID = Identifier.of(SkyStrike.MOD_ID, "missile");

    public static final EntityType<MissileEntity> MISSILE = Registry.register(
            Registries.ENTITY_TYPE,
            MISSILE_ID,
            EntityType.Builder.<MissileEntity>create(MissileEntity::new, SpawnGroup.MISC)
                    .dimensions(0.5f, 0.5f)
                    .maxTrackingRange(16)
                    .trackingTickInterval(1)
                    .build(RegistryKey.of(RegistryKeys.ENTITY_TYPE, MISSILE_ID)));

    public static void init() {}
}
