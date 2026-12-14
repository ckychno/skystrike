package com.skystrike;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ItemGroups;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SkyStrike implements ModInitializer {
    public static final String MOD_ID = "skystrike";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        SkyStrikeConfig.load();
        ModItems.init();
        ModEntities.init();
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(e -> e.add(ModItems.MISSILE));
        ServerTickEvents.END_WORLD_TICK.register(ExplosionFx::tick);
    }
}
