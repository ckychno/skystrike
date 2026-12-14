package com.skystrike;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;

public class SkyStrikeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // the missile is drawn as a flying item (3x size, full brightness)
        EntityRendererRegistry.register(ModEntities.MISSILE, ctx -> new FlyingItemEntityRenderer<>(ctx, 3.0f, true));
    }
}
