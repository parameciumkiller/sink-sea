package com.sinksea.registry;

import com.sinksea.SinkSea;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 原版药水体系里的自定义药水。 */
public final class ModPotions {
    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(Registries.POTION, SinkSea.MOD_ID);

    /** 发光药剂：发光 3 分钟 + 夜视 3 分钟。 */
    public static final DeferredHolder<Potion, Potion> GLOW = POTIONS.register("glow",
            () -> new Potion("glow",
                    new MobEffectInstance(MobEffects.GLOWING, 3600, 0),
                    new MobEffectInstance(MobEffects.NIGHT_VISION, 3600, 0)));

    /** 发光药剂（延长版）：发光 8 分钟 + 夜视 8 分钟。 */
    public static final DeferredHolder<Potion, Potion> LONG_GLOW = POTIONS.register("long_glow",
            () -> new Potion("glow",
                    new MobEffectInstance(MobEffects.GLOWING, 9600, 0),
                    new MobEffectInstance(MobEffects.NIGHT_VISION, 9600, 0)));

    private ModPotions() {
    }
}
