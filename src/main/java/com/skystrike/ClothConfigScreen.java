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
        c.addEntry(e.startFloatField(Text.translatable("config.skystrike.power"), cfg.power)
                .setMin(0.5f).setMax(50f)
                .setDefaultValue(def.power).setSaveConsumer(v -> cfg.power = v).build());
        c.addEntry(e.startIntSlider(Text.translatable("config.skystrike.maxRange"), cfg.maxRange, 16, 256)
                .setDefaultValue(def.maxRange).setSaveConsumer(v -> cfg.maxRange = v).build());
        c.addEntry(e.startIntSlider(Text.translatable("config.skystrike.dropHeight"), cfg.dropHeight, 10, 200)
                .setDefaultValue(def.dropHeight).setSaveConsumer(v -> cfg.dropHeight = v).build());
        c.addEntry(e.startIntSlider(Text.translatable("config.skystrike.dropOffset"), cfg.dropOffset, 0, 100)
                .setDefaultValue(def.dropOffset).setSaveConsumer(v -> cfg.dropOffset = v).build());
        c.addEntry(e.startDoubleField(Text.translatable("config.skystrike.speed"), cfg.speed)
                .setMin(0.5).setMax(6.0)
                .setDefaultValue(def.speed).setSaveConsumer(v -> cfg.speed = v).build());
        c.addEntry(e.startIntSlider(Text.translatable("config.skystrike.cooldown"), cfg.cooldownTicks, 0, 600)
                .setDefaultValue(def.cooldownTicks).setSaveConsumer(v -> cfg.cooldownTicks = v).build());
        c.addEntry(e.startIntSlider(Text.translatable("config.skystrike.smokeTicks"), cfg.smokeTicks, 20, 400)
                .setDefaultValue(def.smokeTicks).setSaveConsumer(v -> cfg.smokeTicks = v).build());

        return b.build();
    }

    private ClothConfigScreen() {}
}
