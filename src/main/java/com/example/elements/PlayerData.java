package com.example.elements;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;

/** Данные игрока. Хранятся в PERSISTED_NBT_TAG, поэтому переживают смерть. */
public class PlayerData {
    public static CompoundNBT get(PlayerEntity p) {
        CompoundNBT root = p.getPersistentData();
        if (!root.contains(PlayerEntity.PERSISTED_NBT_TAG)) root.put(PlayerEntity.PERSISTED_NBT_TAG, new CompoundNBT());
        CompoundNBT saved = root.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
        if (!saved.contains(ElementsMod.ID)) saved.put(ElementsMod.ID, new CompoundNBT());
        return saved.getCompound(ElementsMod.ID);
    }

    public static Element element(PlayerEntity p) {
        return Element.byName(get(p).getString("element"));
    }

    public static CompoundNBT sub(CompoundNBT data, String key) {
        if (!data.contains(key)) data.put(key, new CompoundNBT());
        return data.getCompound(key);
    }
}
