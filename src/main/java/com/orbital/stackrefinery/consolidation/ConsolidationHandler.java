package com.orbital.stackrefinery.consolidation;

import com.orbital.stackrefinery.Config;
import com.orbital.stackrefinery.tracking.ChestTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;

import java.util.*;

public class ConsolidationHandler {

    public static void consolidate(ServerPlayer player) {
        if (player.isSpectator()) return;

        if (ConsolidationQueue.isBusy(player)) {
            player.displayClientMessage(Component.translatable("message.stackrefinery.busy"), true);
            return;
        }

        List<RandomizableContainerBlockEntity> containers = ChestTracker.findContainers(player);
        Set<ConsolidationQueue.Flight> flights = new LinkedHashSet<>();

        for (List<Slot> slots : groupSlots(containers).values()) {
            if (slots.size() <= 1) continue;
            RandomizableContainerBlockEntity destination = chooseDestination(slots);
            gather(player, slots, destination, flights);
            compact(player, slots, destination, flights);
        }

        if (Config.ANIMATIONS.get()) {
            ConsolidationQueue.enqueue(player, flights);
        }
    }

    private static Map<ItemKey, List<Slot>> groupSlots(List<RandomizableContainerBlockEntity> containers) {
        Map<ItemKey, List<Slot>> groups = new LinkedHashMap<>();
        for (RandomizableContainerBlockEntity container : containers) {
            for (int index = 0; index < container.getContainerSize(); index++) {
                ItemStack stack = container.getItem(index);
                if (stack.isEmpty()) continue;
                groups.computeIfAbsent(new ItemKey(stack.getItem(), stack.getTag()), key -> new ArrayList<>())
                        .add(new Slot(container, index));
            }
        }
        return groups;
    }

    private static RandomizableContainerBlockEntity chooseDestination(List<Slot> slots) {
        Map<RandomizableContainerBlockEntity, Integer> totals = new LinkedHashMap<>();
        for (Slot slot : slots) {
            totals.merge(slot.container(), slot.stack().getCount(), Integer::sum);
        }
        return Collections.max(totals.entrySet(), Map.Entry.comparingByValue()).getKey();
    }

    private static void gather(ServerPlayer player, List<Slot> slots, RandomizableContainerBlockEntity destination,
                               Set<ConsolidationQueue.Flight> flights) {
        ItemStack sample = slots.get(0).stack().copy();

        for (Slot source : slots) {
            if (source.container() == destination) continue;

            for (int index = 0; index < destination.getContainerSize() && !source.stack().isEmpty(); index++) {
                ItemStack target = destination.getItem(index);
                if (!target.isEmpty()) {
                    move(player, source, new Slot(destination, index), flights);
                }
            }

            for (int index = 0; index < destination.getContainerSize() && !source.stack().isEmpty(); index++) {
                if (destination.getItem(index).isEmpty() && destination.canPlaceItem(index, sample)) {
                    move(player, source, new Slot(destination, index), flights);
                }
            }
        }
    }

    private static void compact(ServerPlayer player, List<Slot> slots, RandomizableContainerBlockEntity destination,
                                Set<ConsolidationQueue.Flight> flights) {
        List<Slot> remaining = new ArrayList<>(slots.stream()
                .filter(slot -> slot.container() != destination && !slot.stack().isEmpty())
                .toList());
        for (int index = 0; index < destination.getContainerSize(); index++) {
            Slot slot = new Slot(destination, index);
            if (slots.contains(slot)) remaining.add(slot);
        }
        remaining.sort(Comparator.comparingInt((Slot slot) -> slot.stack().getCount()).reversed());

        int into = 0;
        int from = remaining.size() - 1;
        while (into < from) {
            Slot target = remaining.get(into);
            Slot source = remaining.get(from);
            move(player, source, target, flights);

            if (source.stack().isEmpty()) from--;
            if (target.stack().getCount() >= target.stack().getMaxStackSize() || !canMerge(source, target)) into++;
        }
    }

    private static boolean canMerge(Slot source, Slot target) {
        return source.stack().isEmpty() || ItemStack.isSameItemSameTags(source.stack(), target.stack());
    }

    private static void move(ServerPlayer player, Slot from, Slot to, Set<ConsolidationQueue.Flight> flights) {
        ItemStack source = from.stack();
        ItemStack target = to.stack();
        if (source.isEmpty()) return;
        if (!target.isEmpty() && !ItemStack.isSameItemSameTags(source, target)) return;

        int limit = Math.min(source.getMaxStackSize(), to.container().getMaxStackSize());
        int amount = Math.min(source.getCount(), limit - target.getCount());
        if (amount <= 0) return;

        ItemStack shown = source.copyWithCount(1);

        if (target.isEmpty()) {
            to.container().setItem(to.index(), source.copyWithCount(amount));
        } else {
            target.grow(amount);
        }
        source.shrink(amount);
        if (source.isEmpty()) from.container().setItem(from.index(), ItemStack.EMPTY);

        from.container().setChanged();
        to.container().setChanged();

        BlockPos start = from.container().getBlockPos();
        BlockPos end = to.container().getBlockPos();
        if (!start.equals(end)) {
            flights.add(new ConsolidationQueue.Flight(player.serverLevel(), start, end, shown.getItem(), shown.getTag()));
        }
    }

    private record ItemKey(Item item, CompoundTag tag) {}

    private record Slot(RandomizableContainerBlockEntity container, int index) {
        ItemStack stack() {
            return container.getItem(index);
        }
    }
}
