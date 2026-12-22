package com.example.elements.client;

import com.example.elements.*;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.StringTextComponent;

public class QuestScreen extends Screen {
    private static final int ROW = 28, TOP = 30;
    private int scroll;

    public QuestScreen() {
        super(new StringTextComponent("Задания"));
    }

    private int rows() {
        return Math.max(1, (height - TOP - 10) / ROW);
    }

    private int panel() {
        return Math.min(340, width - 20);
    }

    private int have(Quest q) {
        if (q.type != Quest.Type.BRING) return ClientData.data.getCompound("progress").getInt(q.id);
        int n = 0;
        for (ItemStack s : minecraft.player.inventory.items) {
            if (s.getItem().getRegistryName().getPath().equals(q.target)) n += s.getCount();
        }
        return n;
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partial) {
        renderBackground(ms);
        int w = panel(), left = (width - w) / 2;
        String head = "Задания (колесо мыши - листать). Уровень: " + minecraft.player.experienceLevel;
        font.drawShadow(ms, head, width / 2F - font.width(head) / 2F, 12, 0xFFFF55);
        for (int i = 0; i < rows() && i + scroll < Quest.ALL.size(); i++) {
            Quest q = Quest.ALL.get(i + scroll);
            int y = TOP + i * ROW;
            boolean done = ClientData.data.getCompound("claimed").getBoolean(q.id);
            int n = Math.min(have(q), q.count);
            boolean ready = !done && n >= q.count;
            fill(ms, left, y, left + w, y + ROW - 2, 0xCC202020);
            font.drawShadow(ms, q.title, left + 5, y + 3, done ? 0x777777 : 0xFFFFFF);
            String info = (done ? "Выполнено" : n + "/" + q.count) + "   Награда: +" + q.reward + " ур.";
            font.drawShadow(ms, info, left + 5, y + 15, 0xAAAAAA);
            if (!done) {
                fill(ms, left + w - 62, y + 12, left + w - 4, y + 24, ready ? 0xFF2E8B2E : 0xFF555555);
                font.drawShadow(ms, q.type == Quest.Type.BRING ? "Сдать" : "Забрать", left + w - 54, y + 14, 0xFFFFFF);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int w = panel(), left = (width - w) / 2;
        if (button != 0 || mx < left + w - 62 || mx > left + w - 4 || my < TOP) return false;
        int i = (int) (my - TOP) / ROW;
        int inRow = (int) (my - TOP) % ROW;
        if (i >= rows() || i + scroll >= Quest.ALL.size() || inRow < 12 || inRow > 24) return false;
        Network.CHANNEL.sendToServer(new Network.Action(Network.CLAIM, Quest.ALL.get(i + scroll).id));
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double delta) {
        int max = Math.max(0, Quest.ALL.size() - rows());
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(delta)));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (ClientSetup.QUESTS.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
