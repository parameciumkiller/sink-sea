package com.sinksea.registry;

import com.mojang.serialization.Codec;
import com.sinksea.SinkSea;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 自定义数据组件。 */
public final class ModComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, SinkSea.MOD_ID);

    /** 鲨齿附魔标记：带此组件的武器在水里或雨天造成双倍伤害。 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> SHARK_BITE =
            COMPONENTS.registerComponentType("shark_bite",
                    builder -> builder.persistent(Codec.BOOL).networkSynchronized(
                            net.minecraft.network.codec.ByteBufCodecs.BOOL));

    /** 鲨鳞标记：穿齐四件带此标记的盔甲触发全套效果。 */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> SHARK_ARMOR =
            COMPONENTS.registerComponentType("shark_armor",
                    builder -> builder.persistent(Codec.BOOL).networkSynchronized(
                            net.minecraft.network.codec.ByteBufCodecs.BOOL));

    private ModComponents() {
    }
}
