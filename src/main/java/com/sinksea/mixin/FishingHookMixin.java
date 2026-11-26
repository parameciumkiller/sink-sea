package com.sinksea.mixin;

import com.sinksea.registry.ModItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 鮟鱇诱饵 = 钓鱼幸运提升。
 *
 * <p>原版 {@code FishingHook(Player, Level, int luck, int lureSpeed)} 把幸运值存进 final 字段，
 * 钓鱼战利品生成时用 {@code luck + player.getLuck()}。这里在构造时给携带诱饵的玩家
 * <b>(幸运 + 2) × 1.5</b>，相当于在「海之眷顾」基础上再放大一半。</p>
 *
 * <p>handler 的参数顺序必须与目标方法参数一致（Mixin 的要求）：
 * (被修改的变量, 目标方法的全部参数...)。</p>
 */
@Mixin(FishingHook.class)
public abstract class FishingHookMixin {

    @ModifyVariable(method = "<init>(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;II)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static int sinksea$lureLuck(int luck, Player player, Level level, int luckIn, int lureSpeed) {
        return carriesLure(player) ? Math.round((luck + 2) * 1.5F) : luck;
    }

    private static boolean carriesLure(Player player) {
        if (player == null) {
            return false;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.ANGLER_LURE.get())) {
                return true;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.is(ModItems.ANGLER_LURE.get())) {
                return true;
            }
        }
        return false;
    }
}
