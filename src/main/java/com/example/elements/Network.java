package com.example.elements;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

public class Network {
    public static final int SELECT = 0, ABILITY = 1, CLAIM = 2;

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ElementsMod.ID, "main"), () -> "1", "1"::equals, "1"::equals);

    public static void register() {
        CHANNEL.registerMessage(0, Action.class, Action::encode, Action::decode, Action::handle);
        CHANNEL.registerMessage(1, Sync.class, Sync::encode, Sync::decode, Sync::handle);
    }

    public static void sync(ServerPlayerEntity p) {
        CompoundNBT tag = PlayerData.get(p).copy();
        tag.putIntArray("cooldowns", Abilities.remaining(p));
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new Sync(tag));
    }

    public static void message(ServerPlayerEntity p, String text) {
        p.displayClientMessage(new StringTextComponent(text), true);
    }

    public static class Action {
        final int type;
        final String arg;

        public Action(int type, String arg) {
            this.type = type;
            this.arg = arg;
        }

        static void encode(Action a, PacketBuffer buf) {
            buf.writeByte(a.type);
            buf.writeUtf(a.arg);
        }

        static Action decode(PacketBuffer buf) {
            return new Action(buf.readByte(), buf.readUtf(128));
        }

        static void handle(Action a, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayerEntity p = ctx.get().getSender();
                if (p == null || !p.isAlive() || p.isSpectator()) return;
                if (a.type == SELECT) select(p, a.arg);
                else if (a.type == ABILITY) {
                    if (a.arg.matches("[0-5]")) Abilities.use(p, Integer.parseInt(a.arg));
                } else if (a.type == CLAIM) claim(p, a.arg);
            });
            ctx.get().setPacketHandled(true);
        }

        private static void select(ServerPlayerEntity p, String name) {
            Element e = Element.byName(name);
            if (e == null) return;
            if (p.experienceLevel < e.level) {
                message(p, "Нужен " + e.level + " уровень опыта!");
                return;
            }
            PlayerData.get(p).putString("element", e.name());
            Abilities.stopTasks(p);
            message(p, "Выбрана стихия: " + e.title);
            sync(p);
        }

        private static void claim(ServerPlayerEntity p, String id) {
            Quest q = Quest.byId(id);
            if (q == null) return;
            CompoundNBT data = PlayerData.get(p);
            CompoundNBT claimed = PlayerData.sub(data, "claimed");
            if (claimed.getBoolean(q.id)) return;
            if (q.type == Quest.Type.BRING) {
                Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft", q.target));
                int have = 0;
                for (ItemStack s : p.inventory.items) if (s.getItem() == item) have += s.getCount();
                if (have < q.count) {
                    message(p, "Не хватает предметов: " + have + "/" + q.count);
                    return;
                }
                int left = q.count;
                for (ItemStack s : p.inventory.items) {
                    if (left > 0 && s.getItem() == item) {
                        int take = Math.min(left, s.getCount());
                        s.shrink(take);
                        left -= take;
                    }
                }
            } else if (PlayerData.sub(data, "progress").getInt(q.id) < q.count) {
                return;
            }
            claimed.putBoolean(q.id, true);
            p.giveExperienceLevels(q.reward);
            message(p, "Задание выполнено! +" + q.reward + " ур.");
            sync(p);
        }
    }

    public static class Sync {
        final CompoundNBT tag;

        Sync(CompoundNBT tag) {
            this.tag = tag;
        }

        static void encode(Sync s, PacketBuffer buf) {
            buf.writeNbt(s.tag);
        }

        static Sync decode(PacketBuffer buf) {
            return new Sync(buf.readNbt());
        }

        static void handle(Sync s, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ClientData.data = s.tag;
                int[] cd = s.tag.getIntArray("cooldowns");
                if (cd.length == 6) ClientData.cooldowns = cd;
            });
            ctx.get().setPacketHandled(true);
        }
    }
}
