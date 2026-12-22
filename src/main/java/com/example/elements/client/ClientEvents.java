package com.example.elements.client;

import com.example.elements.*;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ElementsMod.ID, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.player == null || mc.isPaused()) return;
        for (int i = 0; i < 6; i++) if (ClientData.cooldowns[i] > 0) ClientData.cooldowns[i]--;
        if (mc.screen != null) return;
        if (ClientSetup.SELECT.consumeClick()) mc.setScreen(new ElementScreen());
        else if (ClientSetup.QUESTS.consumeClick()) mc.setScreen(new QuestScreen());
        for (int i = 0; i < 6; i++) {
            while (ClientSetup.ABILITIES[i].consumeClick()) {
                Network.CHANNEL.sendToServer(new Network.Action(Network.ABILITY, String.valueOf(i)));
            }
        }
    }

    @SubscribeEvent
    public static void hud(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getInstance();
        Element e = Element.byName(ClientData.data.getString("element"));
        if (e == null || mc.options.renderDebug) return;
        MatrixStack ms = event.getMatrixStack();
        mc.font.drawShadow(ms, "Стихия: " + e.title, 5, 5, e.color);
        for (int i = 0; i < 6; i++) {
            int cd = ClientData.cooldowns[i];
            String key = ClientSetup.ABILITIES[i].getTranslatedKeyMessage().getString();
            String text = "[" + key + "] " + e.abilities[i] + (cd > 0 ? " (" + (cd / 20 + 1) + "с)" : "");
            mc.font.drawShadow(ms, text, 5, 17 + i * 11, cd > 0 ? 0xFF888888 : 0xFFFFFFFF);
        }
    }
}
