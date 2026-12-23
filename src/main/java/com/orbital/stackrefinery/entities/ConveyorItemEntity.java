package com.orbital.stackrefinery.entities;

import com.orbital.stackrefinery.Config;
import com.orbital.stackrefinery.registries.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ConveyorItemEntity extends Entity {

    private static final int MIN_DURATION = 10;
    private static final int MAX_DURATION = 100;

    private static final EntityDataAccessor<ItemStack> DATA_ITEM =
            SynchedEntityData.defineId(ConveyorItemEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<BlockPos> DATA_ORIGIN =
            SynchedEntityData.defineId(ConveyorItemEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<BlockPos> DATA_TARGET =
            SynchedEntityData.defineId(ConveyorItemEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> DATA_DURATION =
            SynchedEntityData.defineId(ConveyorItemEntity.class, EntityDataSerializers.INT);

    public ConveyorItemEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public ConveyorItemEntity(Level level, BlockPos origin, BlockPos target, ItemStack stack) {
        this(ModEntities.CONVEYOR_ITEM.get(), level);
        Vec3 start = above(origin);
        setPos(start.x, start.y, start.z);

        double ticks = start.distanceTo(above(target)) * 20.0 / Config.SPEED.get();
        entityData.set(DATA_ITEM, stack.copy());
        entityData.set(DATA_ORIGIN, origin);
        entityData.set(DATA_TARGET, target);
        entityData.set(DATA_DURATION, Mth.clamp((int) ticks, MIN_DURATION, MAX_DURATION));
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(DATA_ITEM, ItemStack.EMPTY);
        entityData.define(DATA_ORIGIN, BlockPos.ZERO);
        entityData.define(DATA_TARGET, BlockPos.ZERO);
        entityData.define(DATA_DURATION, 0);
    }

    @Override
    public void tick() {
        super.tick();

        int duration = getDuration();
        if (duration <= 0) return;

        float progress = Math.min(1.0f, (float) tickCount / duration);
        double eased = progress * progress * (3.0f - 2.0f * progress);

        Vec3 start = above(entityData.get(DATA_ORIGIN));
        Vec3 end = above(entityData.get(DATA_TARGET));
        Vec3 point = start.lerp(end, eased);
        double arc = Math.min(2.0, 0.5 + start.distanceTo(end) * 0.1);
        setPos(point.x, point.y + Math.sin(Math.PI * eased) * arc, point.z);

        if (!level().isClientSide() && tickCount >= duration) {
            discard();
        }
    }

    private static Vec3 above(BlockPos pos) {
        return Vec3.atCenterOf(pos).add(0, 0.5, 0);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {}

    @Override public boolean isPickable() { return false; }
    @Override public boolean isPushedByFluid() { return false; }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 4096; }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    public int getDuration() { return entityData.get(DATA_DURATION); }

    public ItemStack getItemStack() { return entityData.get(DATA_ITEM); }
}
