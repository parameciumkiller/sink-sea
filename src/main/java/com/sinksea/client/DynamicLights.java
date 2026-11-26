package com.sinksea.client;

import com.sinksea.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 客户端动态光源数据。
 *
 * <p><b>线程安全要点</b>：区块网格是在工作线程构建的，那里**不能查实体**（会 ConcurrentModificationException）。
 * 所以光源坐标只在主线程刷新成一份不可变缓存，网格线程只读这份缓存做纯数学计算。</p>
 */
public final class DynamicLights {
    public static final int RANGE = 20;

    /** 一次性持有的灯源数据（避免分三次读取造成数组长度不一致）。 */
    private record Sources(int[] xs, int[] ys, int[] zs) {
    }

    private static final Sources EMPTY = new Sources(new int[0], new int[0], new int[0]);
    private static volatile Sources sources = EMPTY;

    private DynamicLights() {
    }

    /** 主线程每 tick 调用：把"手持灯笼的玩家位置"刷进缓存。 */
    public static void refresh(Minecraft mc) {
        if (mc.level == null) {
            sources = EMPTY;
            return;
        }
        int count = 0;
        int[] nx = new int[mc.level.players().size() + 1];
        int[] ny = new int[nx.length];
        int[] nz = new int[nx.length];
        for (Player player : mc.level.players()) {
            if (emitsLight(player)) {
                BlockPos p = player.blockPosition();
                // 量化到 2 格网格：浮动/上下微调不会导致反复重绘
                nx[count] = p.getX() & ~1;
                ny[count] = p.getY();
                nz[count] = p.getZ() & ~1;
                count++;
            }
        }
        if (mc.player != null && emitsLight(mc.player) && !mc.level.players().contains(mc.player)) {
            BlockPos p = mc.player.blockPosition();
            nx[count] = p.getX() & ~1;
            ny[count] = p.getY();
            nz[count] = p.getZ() & ~1;
            count++;
        }
        sources = new Sources(java.util.Arrays.copyOf(nx, count),
                java.util.Arrays.copyOf(ny, count), java.util.Arrays.copyOf(nz, count));
    }

    /** 渲染线程可安全调用：纯计算，不碰世界数据。 */
    public static int lightAt(BlockPos pos) {
        Sources current = sources;
        int[] lx = current.xs();
        int[] ly = current.ys();
        int[] lz = current.zs();
        int best = 0;
        int rangeSq = RANGE * RANGE;
        for (int i = 0; i < lx.length; i++) {
            int dx = pos.getX() - lx[i];
            int dy = pos.getY() - ly[i];
            int dz = pos.getZ() - lz[i];
            int distSq = dx * dx + dy * dy + dz * dz;
            if (distSq > rangeSq) {
                continue;
            }
            int level = 15 - (int) Math.round(Math.sqrt(distSq) * 0.62D);
            if (level > best) {
                best = level;
            }
        }
        return Math.max(0, Math.min(15, best));
    }

    public static boolean hasSource() {
        return sources.xs().length > 0;
    }

    /** 手持提灯，或身上穿着任意一件流明膜盔甲，都会发光。 */
    private static boolean emitsLight(Player player) {
        return holdsLantern(player) || wearsLumenArmor(player);
    }

    private static boolean wearsLumenArmor(Player player) {
        return player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD)
                        .is(ModItems.LUMEN_HELMET.get())
                || player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST)
                        .is(ModItems.LUMEN_CHESTPLATE.get())
                || player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS)
                        .is(ModItems.LUMEN_LEGGINGS.get())
                || player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET)
                        .is(ModItems.LUMEN_BOOTS.get());
    }

    private static boolean holdsLantern(Player player) {
        return isLantern(player.getMainHandItem()) || isLantern(player.getOffhandItem());
    }

    private static boolean isLantern(ItemStack stack) {
        return stack.is(ModItems.ANGLER_LANTERN.get().asItem());
    }
}
