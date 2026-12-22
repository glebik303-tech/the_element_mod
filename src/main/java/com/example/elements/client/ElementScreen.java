package com.example.elements.client;

import com.example.elements.*;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.StringTextComponent;

/** Открыто, пока зажата H. Наведи мышь и отпусти клавишу (или кликни). */
public class ElementScreen extends Screen {
    private Element hovered;

    public ElementScreen() {
        super(new StringTextComponent("Выбор стихии"));
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partial) {
        renderBackground(ms);
        hovered = null;
        int w = Math.min(100, (width - 30) / 4);
        int left = (width - (w * 4 + 15)) / 2;
        int top = height / 2 - 45;
        int level = minecraft.player.experienceLevel;
        center(ms, "Выбери стихию. Твой уровень: " + level, width / 2, top - 25, 0xFFFFFF);
        for (Element e : Element.values()) {
            int x = left + e.ordinal() * (w + 5);
            boolean open = level >= e.level;
            boolean over = mouseX >= x && mouseX < x + w && mouseY >= top && mouseY < top + 90;
            if (over) hovered = e;
            fill(ms, x, top, x + w, top + 90, over ? 0xFFFFFFFF : 0xFF333333);
            fill(ms, x + 2, top + 2, x + w - 2, top + 88, open ? 0xFF202020 : 0xFF101010);
            fill(ms, x + w / 2 - 12, top + 10, x + w / 2 + 12, top + 34, open ? e.color : 0xFF555555);
            center(ms, e.title, x + w / 2, top + 45, open ? e.color : 0x777777);
            center(ms, "Нужен ур. " + e.level, x + w / 2, top + 60, open ? 0x55FF55 : 0xFF5555);
            center(ms, open ? "Доступна" : "Закрыта", x + w / 2, top + 73, open ? 0x55FF55 : 0xFF5555);
        }
        if (hovered != null) {
            center(ms, hovered.passive, width / 2, top + 100, 0xFFFFAA);
            for (int i = 0; i < 6; i++) {
                int x = width / 2 + (i % 2 == 0 ? -90 : 90);
                center(ms, hovered.abilities[i], x, top + 114 + (i / 2) * 11, 0xCCCCCC);
            }
        }
    }

    private void center(MatrixStack ms, String text, int x, int y, int color) {
        font.drawShadow(ms, text, x - font.width(text) / 2F, y, color);
    }

    private void choose() {
        if (hovered != null) Network.CHANNEL.sendToServer(new Network.Action(Network.SELECT, hovered.name()));
        onClose();
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && hovered != null) {
            choose();
            return true;
        }
        return false;
    }

    @Override
    public boolean keyReleased(int key, int scan, int mods) {
        if (ClientSetup.SELECT.matches(key, scan)) {
            choose();
            return true;
        }
        return super.keyReleased(key, scan, mods);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
