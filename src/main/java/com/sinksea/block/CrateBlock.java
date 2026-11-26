package com.sinksea.block;

import com.mojang.serialization.MapCodec;
import com.sinksea.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * 板条箱：没有界面、不能查看内容物的「储物箱」。
 * <ul>
 *   <li>右键（手上有物品）→ 把主手那一摞并入箱子（**支持同类堆叠**，装不下的留在手上）；</li>
 *   <li>空手右键 → 什么都不发生（不打开界面）；</li>
 *   <li>普通挖掘 → **不掉本体**，爆出内容物 + 几块木板；</li>
 *   <li>**精准采集** → 掉本体（内容物随本体一起带走，不爆出来），放下后内容物还在；</li>
 *   <li>木质材质，硬度和音效都像木头，木制工具即可破坏。</li>
 * </ul>
 */
public class CrateBlock extends BaseEntityBlock {
    public static final MapCodec<CrateBlock> CODEC = simpleCodec(CrateBlock::new);

    public CrateBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrateBlockEntity(pos, state);
    }

    /** 放置时把物品里携带的内容物恢复进方块实体。 */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents != null && level.getBlockEntity(pos) instanceof CrateBlockEntity crate) {
            crate.getItems().clear();
            contents.copyInto(crate.getItems());
            crate.setChanged();
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (stack.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(level.getBlockEntity(pos) instanceof CrateBlockEntity crate)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        boolean moved = crate.insert(stack);
        if (player.getAbilities().instabuild) {
            return ItemInteractionResult.CONSUME;
        }
        if (!moved && !stack.isEmpty()) {
            return ItemInteractionResult.FAIL;
        }
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        return InteractionResult.PASS;
    }

    /**
     * 挖掘掉落：
     * <ul>
     *   <li>精准采集 → 掉本体，把内容物写进物品的 CONTAINER 组件（不撒出来）；</li>
     *   <li>否则 → 不掉本体，把内容物一件件炸出来，再给几块木板。</li>
     * </ul>
     */
    /** 判断主手工具是否带精准采集（1.21 走注册表查附魔）。 */
    private static boolean hasSilkTouch(Player player, Level level) {
        ItemStack tool = player.getMainHandItem();
        if (tool.isEmpty()) {
            return false;
        }
        var lookup = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        var silk = lookup.getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH);
        return EnchantmentHelper.getItemEnchantmentLevel(silk, tool) > 0;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel serverLevel && !player.isCreative()) {
            if (level.getBlockEntity(pos) instanceof CrateBlockEntity crate) {
                boolean silk = hasSilkTouch(player, level);
                if (silk) {
                    ItemStack crateStack = new ItemStack(this);
                    if (!crate.isEmpty()) {
                        crateStack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(crate.getItems()));
                    }
                    Block.popResource(level, pos, crateStack);
                } else {
                    for (ItemStack content : crate.getItems()) {
                        if (!content.isEmpty()) {
                            Block.popResource(level, pos, content);
                        }
                    }
                    int planks = 2 + serverLevel.random.nextInt(3);
                    Block.popResource(level, pos, new ItemStack(Items.OAK_PLANKS, planks));
                }
                crate.clearContent();
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
