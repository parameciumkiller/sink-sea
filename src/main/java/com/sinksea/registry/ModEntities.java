package com.sinksea.registry;

import com.sinksea.SinkSea;
import com.sinksea.entity.AbyssLurker;
import com.sinksea.entity.AbyssRay;
import com.sinksea.entity.GlowJelly;
import com.sinksea.entity.LampAngler;
import com.sinksea.entity.LumenJelly;
import com.sinksea.entity.Clam;
import com.sinksea.entity.Shark;
import com.sinksea.entity.SinkFish;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, SinkSea.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<SinkFish>> SINK_FISH =
            ENTITY_TYPES.register("sink_fish", () -> EntityType.Builder
                    .of(SinkFish::new, MobCategory.WATER_CREATURE)
                    .sized(0.7F, 0.5F)
                    .clientTrackingRange(8)
                    .build("sink_fish"));

    public static final DeferredHolder<EntityType<?>, EntityType<GlowJelly>> GLOW_JELLY =
            ENTITY_TYPES.register("glow_jelly", () -> EntityType.Builder
                    .of(GlowJelly::new, MobCategory.WATER_CREATURE)
                    .sized(0.6F, 0.6F)
                    .clientTrackingRange(8)
                    .build("glow_jelly"));

    public static final DeferredHolder<EntityType<?>, EntityType<AbyssLurker>> ABYSS_LURKER =
            ENTITY_TYPES.register("abyss_lurker", () -> EntityType.Builder
                    .of(AbyssLurker::new, MobCategory.WATER_CREATURE)
                    .sized(1.2F, 0.8F)
                    .clientTrackingRange(10)
                    .build("abyss_lurker"));

    /** 沉沦鲨：单体顶级掠食者。 */
    public static final DeferredHolder<EntityType<?>, EntityType<Shark>> SHARK =
            ENTITY_TYPES.register("shark", () -> EntityType.Builder
                    .of(Shark::new, MobCategory.WATER_CREATURE)
                    .sized(8.0F, 3.2F)
                    .clientTrackingRange(12)
                    .build("shark"));

    /** 灯眼鮟鱇：海床上的精英伏击者。 */
    public static final DeferredHolder<EntityType<?>, EntityType<LampAngler>> LAMP_ANGLER =
            ENTITY_TYPES.register("lamp_angler", () -> EntityType.Builder
                    .of(LampAngler::new, MobCategory.WATER_CREATURE)
                    .sized(1.5F, 1.0F)
                    .clientTrackingRange(12)
                    .build("lamp_angler"));

    public static final DeferredHolder<EntityType<?>, EntityType<LumenJelly>> LUMEN_JELLY =
            ENTITY_TYPES.register("lumen_jelly", () -> EntityType.Builder
                    .of(LumenJelly::new, MobCategory.WATER_CREATURE)
                    .sized(0.7F, 0.7F)
                    .clientTrackingRange(10)
                    .build("lumen_jelly"));


    public static final DeferredHolder<EntityType<?>, EntityType<Clam>> CLAM =
            ENTITY_TYPES.register("clam", () -> EntityType.Builder
                    .of(Clam::new, MobCategory.WATER_CREATURE)
                    .sized(1.2F, 0.8F)
                    .clientTrackingRange(8)
                    .build("clam"));



    public static final DeferredHolder<EntityType<?>, EntityType<AbyssRay>> ABYSS_RAY =
            ENTITY_TYPES.register("abyss_ray", () -> EntityType.Builder
                    .of(AbyssRay::new, MobCategory.WATER_CREATURE)
                    .sized(3.6F, 0.6F)
                    .clientTrackingRange(16)
                    .build("abyss_ray"));

    private ModEntities() {
    }

    public static void onAttributeCreation(EntityAttributeCreationEvent event) {
        event.put(SINK_FISH.get(), SinkFish.createAttributes().build());
        event.put(GLOW_JELLY.get(), GlowJelly.createAttributes().build());
        event.put(LUMEN_JELLY.get(), LumenJelly.createAttributes().build());
        event.put(CLAM.get(), Clam.createAttributes().build());
        event.put(ABYSS_LURKER.get(), AbyssLurker.createAttributes().build());
        event.put(LAMP_ANGLER.get(), LampAngler.createAttributes().build());
        event.put(SHARK.get(), Shark.createAttributes().build());
        event.put(ABYSS_RAY.get(), AbyssRay.createAttributes().build());
    }

    public static void onRegisterSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(SINK_FISH.get(), SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::sinkWaterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);


        event.register(CLAM.get(), SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::sinkWaterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);

        event.register(LUMEN_JELLY.get(), SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::sinkWaterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(GLOW_JELLY.get(), SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::sinkWaterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ABYSS_LURKER.get(), SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::sinkWaterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(SHARK.get(), SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::sinkWaterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(LAMP_ANGLER.get(), SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::sinkWaterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ABYSS_RAY.get(), SpawnPlacementTypes.IN_WATER,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::sinkWaterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    /** 只在地面以下的深水里生成（沉沦海位于 y &lt; -10）。 */
    private static <T extends Entity> boolean sinkWaterSpawnRules(EntityType<T> type, ServerLevelAccessor level,
                                                                  MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return pos.getY() < -8
                && level.getFluidState(pos).is(FluidTags.WATER)
                && level.getBlockState(pos).isAir();
    }
}
