package com.orbital.stackrefinery.consolidation;

import com.orbital.stackrefinery.StackRefinery;
import com.orbital.stackrefinery.entities.ConveyorItemEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;

@Mod.EventBusSubscriber(modid = StackRefinery.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ConsolidationQueue {

    private static final int TICKS_BETWEEN_ITEMS = 3;

    public record Flight(ServerLevel level, BlockPos from, BlockPos to, Item item, CompoundTag tag) {
        private ItemStack createStack() {
            ItemStack stack = new ItemStack(item);
            if (tag != null) stack.setTag(tag.copy());
            return stack;
        }
    }

    private static final Map<UUID, Transfer> transfers = new HashMap<>();

    public static boolean isBusy(ServerPlayer player) {
        return transfers.containsKey(player.getUUID());
    }

    public static void enqueue(ServerPlayer player, Collection<Flight> flights) {
        if (!flights.isEmpty()) {
            transfers.put(player.getUUID(), new Transfer(addExtraVisuals(flights)));
        }
    }

    private static List<Flight> addExtraVisuals(Collection<Flight> flights) {
        List<Flight> visuals = new ArrayList<>();
        int index = 0;
        for (Flight flight : flights) {
            visuals.add(flight);
            if (index++ % 2 == 0) visuals.add(flight);
        }
        return visuals;
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        transfers.values().removeIf(Transfer::tick);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        transfers.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        transfers.clear();
    }

    private static class Transfer {
        private final Deque<Flight> pending;
        private int spawnDelay;
        private int flightTicks;

        private Transfer(Collection<Flight> flights) {
            pending = new ArrayDeque<>(flights);
        }

        private boolean tick() {
            if (flightTicks > 0) flightTicks--;
            if (spawnDelay > 0) spawnDelay--;

            if (spawnDelay == 0 && !pending.isEmpty()) {
                Flight flight = pending.poll();
                ConveyorItemEntity entity = new ConveyorItemEntity(
                        flight.level(), flight.from(), flight.to(), flight.createStack());
                flight.level().addFreshEntity(entity);
                flightTicks = Math.max(flightTicks, entity.getDuration());
                spawnDelay = TICKS_BETWEEN_ITEMS;
            }

            return pending.isEmpty() && flightTicks == 0;
        }
    }
}
