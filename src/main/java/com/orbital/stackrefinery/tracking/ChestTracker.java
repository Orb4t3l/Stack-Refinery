package com.orbital.stackrefinery.tracking;

import com.orbital.stackrefinery.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ChestTracker {

    private static final Set<String> LOCK_NAMES = Set.of(
            "keep", "lock", "locked", "freeze", "froze", "frozen", "protect", "protected");

    public static List<RandomizableContainerBlockEntity> findContainers(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos origin = player.blockPosition();
        int radius = Config.getRadius();
        double radiusSquared = (double) radius * radius;
        List<RandomizableContainerBlockEntity> found = new ArrayList<>();

        for (int chunkX = (origin.getX() - radius) >> 4; chunkX <= (origin.getX() + radius) >> 4; chunkX++) {
            for (int chunkZ = (origin.getZ() - radius) >> 4; chunkZ <= (origin.getZ() + radius) >> 4; chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) continue;

                for (BlockPos pos : List.copyOf(chunk.getBlockEntitiesPos())) {
                    if (origin.distSqr(pos) > radiusSquared) continue;

                    BlockEntity entity = level.getBlockEntity(pos);
                    if (isSupported(entity) && !hasUnopenedLoot(entity) && !isLocked(level, entity)) {
                        found.add((RandomizableContainerBlockEntity) entity);
                    }
                }
            }
        }

        found.sort(Comparator.comparing(BlockEntity::getBlockPos));
        return found;
    }

    private static boolean isLocked(ServerLevel level, BlockEntity entity) {
        if (hasLockName(entity)) return true;

        BlockState state = entity.getBlockState();
        if (!(state.getBlock() instanceof ChestBlock) || state.getValue(ChestBlock.TYPE) == ChestType.SINGLE) {
            return false;
        }

        BlockPos otherHalf = entity.getBlockPos().relative(ChestBlock.getConnectedDirection(state));
        return hasLockName(level.getBlockEntity(otherHalf));
    }

    private static boolean hasLockName(BlockEntity entity) {
        if (!(entity instanceof BaseContainerBlockEntity container)) return false;
        Component name = container.getCustomName();
        return name != null && LOCK_NAMES.contains(name.getString().trim().toLowerCase(Locale.ROOT));
    }

    private static boolean isSupported(BlockEntity entity) {
        if (entity instanceof ChestBlockEntity) return true;
        return Config.INCLUDE_BARRELS.get() && entity instanceof BarrelBlockEntity;
    }

    private static boolean hasUnopenedLoot(BlockEntity entity) {
        return entity.saveWithoutMetadata().contains("LootTable");
    }
}
