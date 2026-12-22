package com.example.elements;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

@Mod(ElementsMod.ID)
public class ElementsMod {
    public static final String ID = "elements";

    public ElementsMod() {
        Network.register();
        MinecraftForge.EVENT_BUS.register(new CommonEvents());
    }
}
