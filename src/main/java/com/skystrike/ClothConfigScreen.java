package com.skystrike;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Settings screen (needs Cloth Config). */
final class ClothConfigScreen {
    static Screen build(Screen parent) {
        SkyStrikeConfig cfg = SkyStrikeConfig.INSTANCE;
        SkyStrikeConfig def = new SkyStrikeConfig();

        ConfigBuilder b = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.translatable("config.skystrike.title"))
                .setSavingRunnable(SkyStrikeConfig::save);
        ConfigCategory c = b.getOrCreateCategory(Text.translatable("config.skystrike.general"));
        ConfigEntryBuilder e = b.entryBuilder();

        c.addEntry(e.startBooleanToggle(Text.translatable("config.skystrike.enabled"), cfg.enabled)
                .setDefaultValue(def.enabled).setSaveConsumer(v -> cfg.enabled = v).build());
        c.addEntry(e.startBooleanToggle(Text.translatable("config.skystrike.destroyBlocks"), cfg.destroyBlocks)
                .setDefaultValue(def.destroyBlocks).setSaveConsumer(v -> cfg.destroyBlocks = v).build());
        c.addEntry(e.startBooleanToggle(Text.translatable("config.skystrike.debug"), cfg.debug)
                .setDefaultValue(def.debug).setSaveConsumer(v -> cfg.debug = v).build());
        c.addEntry(e.startFloatField(Text.translatable("config.skystrike.power"), cfg.power)
                .setMin(0.5f).setMax(50f)
                .setDefaultValue(def.power).setSaveConsumer(v -> cfg.power = v).build());
        c.addEntry(e.startIntSlider(Text.translatable("config.skystrike.maxRange"), cfg.maxRange, 16, 256)
                .setDefaultValue(def.maxRange).setSaveConsumer(v -> cfg.maxRange = v).build());
        c.addEntry(e.startIntSlider(Text.translatable("config.skystrike.startDistance"), cfg.startDistance, 20, 200)
                .setDefaultValue(def.startDistance).setSaveConsumer(v -> cfg.startDistance = v).build());
        c.addEntry(e.startIntSlider(Text.translatable("config.skystrike.cruiseHeight"), cfg.cruiseHeight, 10, 200)
                .setDefaultValue(def.cruiseHeight).setSaveConsumer(v -> cfg.cruiseHeight = v).build());
        c.addEntry(e.startIntSlider(Text.translatable("config.skystrike.diveDistance"), cfg.diveDistance, 10, 150)
                .setDefaultValue(def.diveDistance).setSaveConsumer(v -> cfg.diveDistance = v).build());
        c.addEntry(e.startDoubleField(Text.translatable("config.skystrike.cruiseSpeed"), cfg.cruiseSpeed)
                .setMin(0.2).setMax(4.0)
                .setDefaultValue(def.cruiseSpeed).setSaveConsumer(v -> cfg.cruiseSpeed = v).build());
        c.addEntry(e.startDoubleField(Text.translatable("config.skystrike.diveSpeed"), cfg.diveSpeed)
                .setMin(0.5).setMax(6.0)
                .setDefaultValue(def.diveSpeed).setSaveConsumer(v -> cfg.diveSpeed = v).build());
        c.addEntry(e.startIntSlider(Text.translatable("config.skystrike.cooldown"), cfg.cooldownTicks, 0, 600)
                .setDefaultValue(def.cooldownTicks).setSaveConsumer(v -> cfg.cooldownTicks = v).build());
        c.addEntry(e.startIntSlider(Text.translatable("config.skystrike.smokeTicks"), cfg.smokeTicks, 20, 400)
                .setDefaultValue(def.smokeTicks).setSaveConsumer(v -> cfg.smokeTicks = v).build());

        return b.build();
    }

    private ClothConfigScreen() {}
}
