package com.skystrike;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

/** Plain vanilla settings screen: works without Cloth Config. */
public class SimpleConfigScreen extends Screen {
    private final Screen parent;

    public SimpleConfigScreen(Screen parent) {
        super(Text.translatable("config.skystrike.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        SkyStrikeConfig cfg = SkyStrikeConfig.INSTANCE;
        int w = 240;
        int x = this.width / 2 - w / 2;
        int y = this.height / 4;

        addDrawableChild(CyclingButtonWidget.onOffBuilder(cfg.enabled)
                .build(x, y, w, 20, Text.translatable("config.skystrike.enabled"), (b, v) -> {
                    cfg.enabled = v;
                    SkyStrikeConfig.save();
                }));
        addDrawableChild(CyclingButtonWidget.onOffBuilder(cfg.destroyBlocks)
                .build(x, y + 26, w, 20, Text.translatable("config.skystrike.destroyBlocks"), (b, v) -> {
                    cfg.destroyBlocks = v;
                    SkyStrikeConfig.save();
                }));
        addDrawableChild(CyclingButtonWidget.onOffBuilder(cfg.debug)
                .build(x, y + 52, w, 20, Text.translatable("config.skystrike.debug"), (b, v) -> {
                    cfg.debug = v;
                    SkyStrikeConfig.save();
                }));
        addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, b -> close())
                .dimensions(x, y + 90, w, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 20, 0xFFFFFF);
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(parent);
    }
}
