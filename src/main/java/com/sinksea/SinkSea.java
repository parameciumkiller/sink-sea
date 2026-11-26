package com.sinksea;

import com.mojang.logging.LogUtils;
import com.sinksea.registry.ModBlockEntities;
import com.sinksea.registry.ModEffects;
import com.sinksea.registry.ModBlocks;
import com.sinksea.registry.ModEntities;
import com.sinksea.registry.ModItems;
import com.sinksea.registry.ModTabs;
import com.sinksea.world.ModFeatures;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * 沉沦海（Sink Sea）。
 * <p>在沙漠地下生成巨大的含水空腔，并把空腔范围染成专属生物群系 {@code sink_sea:sink_sea}。</p>
 */
@Mod(SinkSea.MOD_ID)
public class SinkSea {
    public static final String MOD_ID = "sink_sea";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SinkSea(IEventBus modBus, ModContainer container) {
        // 公开可调参数（config/sink_sea-common.toml）
        container.registerConfig(ModConfig.Type.COMMON, SinkSeaConfig.SPEC);

        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITY_TYPES.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModEffects.MOB_EFFECTS.register(modBus);
        ModFeatures.FEATURES.register(modBus);
        ModTabs.TABS.register(modBus);
        com.sinksea.registry.ModStructures.STRUCTURE_TYPES.register(modBus);
        com.sinksea.registry.ModStructures.PIECE_TYPES.register(modBus);
        com.sinksea.registry.ModComponents.COMPONENTS.register(modBus);
        com.sinksea.registry.ModRecipes.SERIALIZERS.register(modBus);
        com.sinksea.registry.ModPotions.POTIONS.register(modBus);
        com.sinksea.registry.ModArmorMaterials.ARMOR_MATERIALS.register(modBus);

        // 装了 TerraBlender 就把沉沦海注册成主世界真实群系区（否则退回标签方案）
        if (net.neoforged.fml.ModList.get().isLoaded("terrablender")) {
            com.sinksea.compat.SinkSeaTerraBlender.init();
        }
        modBus.addListener(com.sinksea.registry.ModTabs::onBuildTab);

        modBus.addListener(ModEntities::onAttributeCreation);
        modBus.addListener(ModEntities::onRegisterSpawnPlacements);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
