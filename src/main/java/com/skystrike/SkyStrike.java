package com.skystrike;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ItemGroups;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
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
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(e -> e.add(ModItems.SHAHED));
        ServerTickEvents.END_WORLD_TICK.register(ExplosionFx::tick);

        // /skystrike on | off | status  (operators)
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("skystrike")
                        .requires(src -> src.hasPermissionLevel(2))
                        .then(CommandManager.literal("on").executes(ctx -> {
                            SkyStrikeConfig.INSTANCE.enabled = true;
                            SkyStrikeConfig.save();
                            ctx.getSource().sendFeedback(() -> Text.translatable("message.skystrike.now_on"), true);
                            return 1;
                        }))
                        .then(CommandManager.literal("off").executes(ctx -> {
                            SkyStrikeConfig.INSTANCE.enabled = false;
                            SkyStrikeConfig.save();
                            ctx.getSource().sendFeedback(() -> Text.translatable("message.skystrike.now_off"), true);
                            return 1;
                        }))
                        .then(CommandManager.literal("status").executes(ctx -> {
                            boolean on = SkyStrikeConfig.INSTANCE.enabled;
                            ctx.getSource().sendFeedback(() -> Text.translatable(
                                    on ? "message.skystrike.now_on" : "message.skystrike.now_off"), false);
                            return 1;
                        }))));
    }
}
