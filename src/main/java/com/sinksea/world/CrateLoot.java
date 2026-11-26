package com.sinksea.world;

import com.sinksea.SinkSea;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.ArrayList;
import java.util.List;

/**
 * 板条箱战利品：一把钥匙对应一张 <b>JSON 战利品表</b>，整合包作者可以直接改/替换。
 *
 * <ul>
 *   <li>{@link Kind#LIGHTHOUSE} → {@code sink_sea:chest/lighthouse}（唯一能开出鲨鳞锻造模板）；</li>
 *   <li>{@link Kind#GROUND} → {@code sink_sea:chest/ground}；</li>
 *   <li>{@link Kind#GROVE} → {@code sink_sea:chest/grove}（不掉锻造模板）。</li>
 * </ul>
 *
 * <p>表放在 {@code data/sink_sea/loot_table/chest/*.json}，rolls/entries 全部可改。</p>
 */
public final class CrateLoot {
    public enum Kind {
        LIGHTHOUSE,
        GROUND,
        GROVE
    }

    private CrateLoot() {
    }

    public static ResourceKey<LootTable> tableOf(Kind kind) {
        return ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
                SinkSea.id("chest/" + kind.name().toLowerCase(java.util.Locale.ROOT)));
    }

    /** 按战利品表抽取；表缺失时返回空表（不会崩存档）。 */
    public static List<ItemStack> roll(net.minecraft.server.MinecraftServer server, RandomSource random, Kind kind) {
        List<ItemStack> out = new ArrayList<>();
        if (server == null) {
            return out;
        }
        try {
            LootTable table = server.reloadableRegistries().getLootTable(tableOf(kind));
            LootParams params = new LootParams.Builder(server.overworld())
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN,
                            net.minecraft.world.phys.Vec3.ZERO)
                    .withLuck(0.0F)
                    .create(LootContextParamSets.CHEST);
            out.addAll(table.getRandomItems(params, random));
        } catch (Throwable throwable) {
            SinkSea.LOGGER.warn("[sink_sea] 读取板条箱战利品表失败（{}）：{}", kind, throwable.toString());
        }
        return out;
    }
}
