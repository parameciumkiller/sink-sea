package com.sinksea.block;

import com.sinksea.registry.ModBlockEntities;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 板条箱的方块实体：没有任何 GUI，只保存物品。
 * <ul>
 *   <li>右键可以把手上的物品塞进去；</li>
 *   <li>看不到里面装了什么；</li>
 *   <li>挖掉时把所有内容物爆出来（由 {@link CrateBlock#playerWillDestroy} 负责）。</li>
 * </ul>
 */
public class CrateBlockEntity extends BlockEntity implements Container {
    public static final int SLOTS = 27;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);

    public CrateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRATE.get(), pos, state);
    }

    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    /** 把手上的物品放进箱子：**先并入同类未满的堆**，再找空槽；装不下的部分留在手上。 */
    public boolean insert(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        boolean changed = false;
        // 1) 并入同类堆
        for (int i = 0; i < SLOTS && !stack.isEmpty(); i++) {
            ItemStack slot = this.items.get(i);
            if (slot.isEmpty() || !ItemStack.isSameItemSameComponents(slot, stack)) {
                continue;
            }
            int space = Math.min(slot.getMaxStackSize(), 64) - slot.getCount();
            if (space <= 0) {
                continue;
            }
            int move = Math.min(space, stack.getCount());
            slot.grow(move);
            stack.shrink(move);
            changed = true;
        }
        // 2) 剩余部分塞空槽
        for (int i = 0; i < SLOTS && !stack.isEmpty(); i++) {
            if (!this.items.get(i).isEmpty()) {
                continue;
            }
            int move = Math.min(stack.getMaxStackSize(), stack.getCount());
            ItemStack copy = stack.copyWithCount(move);
            stack.shrink(move);
            this.items.set(i, copy);
            changed = true;
        }
        if (changed) {
            this.setChanged();
        }
        return changed;
    }

    // ── Container 实现 ────────────────────────────────────────────────
    @Override
    public int getContainerSize() {
        return SLOTS;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(this.items, slot, amount);
        if (!result.isEmpty()) {
            this.setChanged();
        }
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        this.items.clear();
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.clear();
        ContainerHelper.loadAllItems(tag, this.items, registries);
    }
}
