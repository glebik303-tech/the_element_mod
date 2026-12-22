package com.example.elements;

import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppingEvent;

public class CommonEvents {
    private static void progress(PlayerEntity player, Quest.Type type, String target) {
        if (!(player instanceof ServerPlayerEntity)) return;
        CompoundNBT data = PlayerData.get(player);
        CompoundNBT progress = PlayerData.sub(data, "progress");
        boolean changed = false;
        for (Quest q : Quest.ALL) {
            if (q.type != type || !q.target.equals(target)) continue;
            int now = progress.getInt(q.id);
            if (now >= q.count) continue;
            progress.putInt(q.id, now + 1);
            changed = true;
            if (now + 1 == q.count) Network.message((ServerPlayerEntity) player, "Задание готово! Нажми N");
        }
        if (changed) Network.sync((ServerPlayerEntity) player);
    }

    @SubscribeEvent
    public void onKill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof PlayerEntity)) return;
        ResourceLocation id = event.getEntityLiving().getType().getRegistryName();
        if (id != null) progress((PlayerEntity) event.getSource().getEntity(), Quest.Type.KILL, id.getPath());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBreak(BlockEvent.BreakEvent event) {
        if (event.isCanceled()) return;
        // стену земли нельзя разобрать на блоки
        if (Abilities.isTemp(event.getWorld(), event.getPos())) {
            event.setCanceled(true);
            event.getWorld().setBlock(event.getPos(), Blocks.AIR.defaultBlockState(), 3);
            return;
        }
        ResourceLocation id = event.getState().getBlock().getRegistryName();
        if (id != null) progress(event.getPlayer(), Quest.Type.BREAK, id.getPath());
    }

    @SubscribeEvent
    public void onFish(ItemFishedEvent event) {
        progress(event.getPlayer(), Quest.Type.FISH, "any");
    }

    @SubscribeEvent
    public void onBreed(BabyEntitySpawnEvent event) {
        if (event.getCausedByPlayer() != null) progress(event.getCausedByPlayer(), Quest.Type.BREED, "any");
    }

    @SubscribeEvent
    public void onFall(LivingFallEvent event) {
        if (!(event.getEntityLiving() instanceof ServerPlayerEntity)) return;
        ServerPlayerEntity p = (ServerPlayerEntity) event.getEntityLiving();
        if (PlayerData.element(p) == Element.AIR || Abilities.hasNoFall(p)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayerEntity)) return;
        if (event.player.tickCount % 40 != 0) return;
        Element e = PlayerData.element(event.player);
        if (e == Element.EARTH) passive(event.player, Effects.DAMAGE_RESISTANCE);
        if (e == Element.WATER) passive(event.player, Effects.WATER_BREATHING);
        if (e == Element.FIRE) passive(event.player, Effects.FIRE_RESISTANCE);
    }

    private static void passive(PlayerEntity p, Effect effect) {
        p.addEffect(new EffectInstance(effect, 100, 0, true, false));
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) Abilities.tick();
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        sync(event.getPlayer());
    }

    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        sync(event.getPlayer());
    }

    @SubscribeEvent
    public void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        sync(event.getPlayer());
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getPlayer() instanceof ServerPlayerEntity) Abilities.stopTasks((ServerPlayerEntity) event.getPlayer());
    }

    @SubscribeEvent
    public void onStopping(FMLServerStoppingEvent event) {
        Abilities.shutdown();
    }

    private static void sync(PlayerEntity p) {
        if (p instanceof ServerPlayerEntity) Network.sync((ServerPlayerEntity) p);
    }
}
