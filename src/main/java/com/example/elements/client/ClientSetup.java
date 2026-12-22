package com.example.elements.client;

import com.example.elements.ElementsMod;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ElementsMod.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientSetup {
    private static final String CATEGORY = "key.categories.elements";
    public static final KeyBinding SELECT = key("select", GLFW.GLFW_KEY_H);
    public static final KeyBinding QUESTS = key("quests", GLFW.GLFW_KEY_N);
    public static final KeyBinding[] ABILITIES = {
            key("ability1", GLFW.GLFW_KEY_Z), key("ability2", GLFW.GLFW_KEY_X), key("ability3", GLFW.GLFW_KEY_C),
            key("ability4", GLFW.GLFW_KEY_V), key("ability5", GLFW.GLFW_KEY_B), key("ultimate", GLFW.GLFW_KEY_G)
    };

    private static KeyBinding key(String name, int code) {
        return new KeyBinding("key.elements." + name, code, CATEGORY);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        ClientRegistry.registerKeyBinding(SELECT);
        ClientRegistry.registerKeyBinding(QUESTS);
        for (KeyBinding k : ABILITIES) ClientRegistry.registerKeyBinding(k);
    }
}
