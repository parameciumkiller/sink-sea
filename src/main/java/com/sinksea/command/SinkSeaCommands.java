package com.sinksea.command;

import com.mojang.brigadier.context.CommandContext;
import com.sinksea.SinkSea;
import com.sinksea.registry.ModBlocks;
import com.sinksea.world.SinkSeaBiomes;
import com.sinksea.world.SinkSeaFeature;
import com.sinksea.world.SinkholeBuilder;
import com.sinksea.world.SinkSeaShape;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** 调试与验收用命令：/sinksea info 查看当前群系，/sinksea goto 传送到沉沦海上方的空气空腔。 */
@EventBusSubscriber(modid = SinkSea.MOD_ID)
public final class SinkSeaCommands {
    private SinkSeaCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("sinksea")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("info").executes(SinkSeaCommands::info))
                .then(Commands.literal("geode").executes(SinkSeaCommands::gotoGeode))
                .then(Commands.literal("lighthouse").executes(SinkSeaCommands::gotoLighthouse))
                .then(Commands.literal("digsite").executes(SinkSeaCommands::gotoDigSite))
                .then(Commands.literal("sinkhole").executes(SinkSeaCommands::gotoSinkhole))
                .then(Commands.literal("grove").executes(SinkSeaCommands::gotoGrove))
                .then(Commands.literal("mound").executes(SinkSeaCommands::gotoMound))
                .then(Commands.literal("ruins").executes(SinkSeaCommands::gotoRuins))
                .then(Commands.literal("bones").executes(SinkSeaCommands::gotoBones))
                .then(Commands.literal("shore").executes(SinkSeaCommands::gotoShore)));
    }

    /** 传送到最近的「晶体洞」。 */
    private static int gotoGeode(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.literal("需要玩家身份执行"));
            return 0;
        }
        ServerLevel level = player.serverLevel();
        var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(com.sinksea.SinkSea.MOD_ID, "geode"));
        var found = level.findNearestMapStructure(tag, player.blockPosition(), 100, false);
        if (found == null) {
            context.getSource().sendFailure(Component.literal("[sink_sea] 附近 100 区块内没找到晶体洞"));
            return 0;
        }
        int x = found.getX();
        int z = found.getZ();
        int y = found.getY() > level.getMinBuildHeight() + 2 ? found.getY() : 60;
        player.connection.teleport(x + 0.5D, y + 2.0D, z + 0.5D, 0.0F, 10.0F);
        String msg = "[sink_sea] 最近的晶体洞：" + x + "," + y + "," + z;
        com.sinksea.SinkSea.LOGGER.debug(msg);
        context.getSource().sendSuccess(() -> Component.literal(msg), false);
        return 1;
    }

    /** 传送到最近的「水下森林」。 */
    private static int gotoGrove(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.literal("需要玩家身份执行"));
            return 0;
        }
        ServerLevel level = player.serverLevel();
        var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(com.sinksea.SinkSea.MOD_ID, "grove"));
        var found = level.findNearestMapStructure(tag, player.blockPosition(), 100, false);
        if (found == null) {
            context.getSource().sendFailure(Component.literal("[sink_sea] 附近 100 区块内没找到水下森林"));
            return 0;
        }
        int x = found.getX();
        int z = found.getZ();
        int y = found.getY() > level.getMinBuildHeight() + 2 ? found.getY() : 60;
        player.connection.teleport(x + 0.5D, y + 2.0D, z + 0.5D, 0.0F, 10.0F);
        String msg = "[sink_sea] 最近的水下森林：" + x + "," + y + "," + z;
        com.sinksea.SinkSea.LOGGER.debug(msg);
        context.getSource().sendSuccess(() -> Component.literal(msg), false);
        return 1;
    }

    /** 在一个区块里找「本身是水、水平邻格是实心岩」的列。 */
    private static int[] findWallAt(ServerLevel level, int chunkX, int chunkZ) {
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        for (int lx = 0; lx < 16; lx += 2) {
            for (int lz = 0; lz < 16; lz += 2) {
                int x = baseX + lx;
                int z = baseZ + lz;
                for (int y = 20; y > -50; y -= 4) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!level.getBlockState(pos).is(Blocks.WATER)) {
                        continue;
                    }
                    for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                        net.minecraft.world.level.block.state.BlockState side = level.getBlockState(pos.relative(d));
                        if (side.blocksMotion() && !side.is(Blocks.WATER)) {
                            return new int[]{x, y, z, d.getStepX(), d.getStepZ()};
                        }
                    }
                }
            }
        }
        return null;
    }

    /** 传送到最近的「风蚀岩柱」。 */
    private static int gotoMound(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.literal("需要玩家身份执行"));
            return 0;
        }
        ServerLevel level = player.serverLevel();
        var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(com.sinksea.SinkSea.MOD_ID, "mound"));
        var found = level.findNearestMapStructure(tag, player.blockPosition(), 100, false);
        if (found == null) {
            context.getSource().sendFailure(Component.literal("[sink_sea] 附近 100 区块内没找到风蚀高地"));
            return 0;
        }
        int x = found.getX();
        int z = found.getZ();
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z);
        player.connection.teleport(x + 0.5D, y + 2.0D, z + 0.5D, 0.0F, 10.0F);
        String msg = "[sink_sea] 最近的风蚀高地：" + x + "," + y + "," + z;
        com.sinksea.SinkSea.LOGGER.debug(msg);
        context.getSource().sendSuccess(() -> Component.literal(msg), false);
        return 1;
    }

    /** 传送到最近的「遗迹残件」。 */
    private static int gotoRuins(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.literal("需要玩家身份执行"));
            return 0;
        }
        ServerLevel level = player.serverLevel();
        var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(com.sinksea.SinkSea.MOD_ID, "ruins"));
        var found = level.findNearestMapStructure(tag, player.blockPosition(), 100, false);
        if (found == null) {
            context.getSource().sendFailure(Component.literal("[sink_sea] 附近 100 区块内没找到遗迹残件"));
            return 0;
        }
        int x = found.getX();
        int z = found.getZ();
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z);
        player.connection.teleport(x + 0.5D, y + 2.0D, z + 0.5D, 0.0F, 10.0F);
        String msg = "[sink_sea] 最近的遗迹残件：" + x + "," + y + "," + z;
        com.sinksea.SinkSea.LOGGER.debug(msg);
        context.getSource().sendSuccess(() -> Component.literal(msg), false);
        return 1;
    }

    /** 沿区块螺旋找满足条件的区块，传送到它中心的地表上方。 */
    private static int teleportToSurfaceFeature(CommandContext<CommandSourceStack> context, String name,
                                                java.util.function.Predicate<net.minecraft.world.level.ChunkPos> test,
                                                double extraHeight) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.literal("需要玩家身份执行"));
            return 0;
        }
        ServerLevel level = player.serverLevel();
        int pcx = player.getBlockX() >> 4;
        int pcz = player.getBlockZ() >> 4;
        long seed = level.getSeed();
        for (int radius = 0; radius <= 96; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (radius > 0 && Math.abs(dx) != radius && Math.abs(dz) != radius) {
                        continue;
                    }
                    var chunkPos = new net.minecraft.world.level.ChunkPos(pcx + dx, pcz + dz);
                    if (!test.test(chunkPos)) {
                        continue;
                    }
                    int x = chunkPos.getMinBlockX() + 8;
                    int z = chunkPos.getMinBlockZ() + 8;
                    // 只有真的属于沉沦海区域（退潮荒漠）才传送
                    if (!level.getBiome(new BlockPos(x, level.getHeight(
                            net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z), z))
                            .is(com.sinksea.world.SinkSeaBiomes.SCORCHED_FLATS)) {
                        continue;
                    }
                    int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z);
                    player.connection.teleport(x + 0.5D, y + extraHeight, z + 0.5D, 0.0F, 20.0F);
                    String msg = "[sink_sea] 最近的" + name + "：" + x + "," + y + "," + z;
                    com.sinksea.SinkSea.LOGGER.debug(msg);
                    context.getSource().sendSuccess(() -> Component.literal(msg), false);
                    return 1;
                }
            }
        }
        context.getSource().sendFailure(Component.literal("[sink_sea] 附近没找到" + name));
        return 0;
    }

    /** 传送到最近的「尸骨遗骸」。 */
    private static int gotoBones(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.literal("需要玩家身份执行"));
            return 0;
        }
        ServerLevel level = player.serverLevel();
        var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(com.sinksea.SinkSea.MOD_ID, "bones"));
        var found = level.findNearestMapStructure(tag, player.blockPosition(), 100, false);
        if (found == null) {
            context.getSource().sendFailure(Component.literal("[sink_sea] 附近 100 区块内没找到尸骨遗骸"));
            return 0;
        }
        int x = found.getX();
        int z = found.getZ();
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z);
        player.connection.teleport(x + 0.5D, y + 2.0D, z + 0.5D, 0.0F, 10.0F);
        String msg = "[sink_sea] 最近的尸骨遗骸：" + x + "," + y + "," + z;
        com.sinksea.SinkSea.LOGGER.debug(msg);
        context.getSource().sendSuccess(() -> Component.literal(msg), false);
        return 1;
    }

    /** 传送到最近的「塌陷盐壳入口」地表。 */
    private static int gotoSinkhole(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.literal("需要玩家身份执行"));
            return 0;
        }
        ServerLevel level = player.serverLevel();
        long seed = level.getSeed();
        int pcx = player.getBlockX() >> 4;
        int pcz = player.getBlockZ() >> 4;
        for (int radius = 0; radius <= 32; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (radius > 0 && Math.abs(dx) != radius && Math.abs(dz) != radius) {
                        continue;
                    }
                    int cx = pcx + dx;
                    int cz = pcz + dz;
                    if (!SinkholeBuilder.isSinkholeChunk(seed, cx, cz)) {
                        continue;
                    }
                    BlockPos center = SinkholeBuilder.sinkholeCenter(seed, cx, cz);
                    int x = center.getX();
                    int z = center.getZ();
                    int surfaceY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,
                            x, z);
                    player.connection.teleport(x + 0.5D, surfaceY + 1.0D, z + 4.5D, 0.0F, 35.0F);
                    String message = "[sink_sea] 最近的塌陷盐壳入口：区块(" + cx + "," + cz + ")，中心 (" + x + ","
                            + surfaceY + "," + z + ")";
                    SinkSea.LOGGER.debug(message);
                    context.getSource().sendSuccess(() -> Component.literal(message), false);
                    return 1;
                }
            }
        }
        context.getSource().sendFailure(Component.literal("[sink_sea] 附近 32 区块内没找到塌陷入口（换方向再试）"));
        return 0;
    }

    /** 传送到最近的「考古点」。 */
    private static int gotoDigSite(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.literal("需要玩家身份执行"));
            return 0;
        }
        ServerLevel level = player.serverLevel();
        var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(com.sinksea.SinkSea.MOD_ID, "dig"));
        var found = level.findNearestMapStructure(tag, player.blockPosition(), 100, false);
        if (found == null) {
            context.getSource().sendFailure(Component.literal("[sink_sea] 附近 100 区块内没找到考古点"));
            return 0;
        }
        int x = found.getX();
        int z = found.getZ();
        int y = found.getY() > level.getMinBuildHeight() + 2 ? found.getY() : 60;
        player.connection.teleport(x + 0.5D, y + 2.0D, z + 0.5D, 0.0F, 10.0F);
        String msg = "[sink_sea] 最近的考古点：" + x + "," + y + "," + z;
        com.sinksea.SinkSea.LOGGER.debug(msg);
        context.getSource().sendSuccess(() -> Component.literal(msg), false);
        return 1;
    }

    /** 传送到最近的「沉没灯塔」。 */
    private static int gotoLighthouse(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.literal("需要玩家身份执行"));
            return 0;
        }
        ServerLevel level = player.serverLevel();
        var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(com.sinksea.SinkSea.MOD_ID, "lighthouse"));
        var found = level.findNearestMapStructure(tag, player.blockPosition(), 100, false);
        if (found == null) {
            context.getSource().sendFailure(Component.literal("[sink_sea] 附近 100 区块内没找到沉没灯塔"));
            return 0;
        }
        int x = found.getX();
        int z = found.getZ();
        int y = found.getY() > level.getMinBuildHeight() + 2 ? found.getY() : 60;
        player.connection.teleport(x + 0.5D, y + 2.0D, z + 0.5D, 0.0F, 10.0F);
        String msg = "[sink_sea] 最近的沉没灯塔：" + x + "," + y + "," + z;
        com.sinksea.SinkSea.LOGGER.debug(msg);
        context.getSource().sendSuccess(() -> Component.literal(msg), false);
        return 1;
    }

    /** 传送到附近一处「浅水近岸」，用来观察海腔侧壁的轮廓。 */
    private static int gotoShore(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.literal("需要玩家身份执行"));
            return 0;
        }
        ServerLevel level = player.serverLevel();
        int px = player.getBlockX();
        int pz = player.getBlockZ();
        int minY = level.getMinBuildHeight();
        for (int r = 12; r <= 400; r += 8) {
            for (int[] dir : SinkSeaCommands.SHORE_DIRS) {
                int x = px + dir[0] * r;
                int z = pz + dir[1] * r;
                int top = Integer.MIN_VALUE;
                int bottom = Integer.MAX_VALUE;
                for (int y = 40; y >= minY; y--) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (level.getBlockState(pos).is(Blocks.WATER) && level.getBiome(pos).is(SinkSeaBiomes.SINK_SEA)) {
                        if (top == Integer.MIN_VALUE) {
                            top = y;
                        }
                        bottom = y;
                    } else if (top != Integer.MIN_VALUE) {
                        break;
                    }
                }
                if (top == Integer.MIN_VALUE) {
                    continue;
                }
                int depth = top - bottom;
                if (depth >= 3 && depth <= 14) {
                    player.teleportTo(level, x + 0.5D, bottom + 2.5D, z + 0.5D, player.getYRot(), 10.0F);
                    String message = "[sink_sea] 近岸浅水：" + new BlockPos(x, top, z).toShortString() + "（水深 " + depth + "）";
                    SinkSea.LOGGER.debug(message);
                    context.getSource().sendSuccess(() -> Component.literal(message), false);
                    return 1;
                }
            }
        }
        context.getSource().sendFailure(Component.literal("[sink_sea] 附近没找到浅水近岸"));
        return 0;
    }

    private static final int[][] SHORE_DIRS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    private static int info(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player == null) {
            context.getSource().sendFailure(Component.literal("需要玩家身份执行"));
            return 0;
        }
        ServerLevel level = player.serverLevel();
        BlockPos pos = player.blockPosition();
        Holder<Biome> here = level.getBiome(pos);
        BlockPos deepPos = new BlockPos(pos.getX(), level.getMinBuildHeight() + 3, pos.getZ());
        Holder<Biome> deep = level.getBiome(deepPos);
        String message = String.format("[sink_sea] pos=%s 此处群系=%s(%s) 世界底部群系=%s(%s) 底部是水=%s",
                pos.toShortString(),
                here.unwrapKey().map(k -> k.location().toString()).orElse("?"), here.is(SinkSeaBiomes.SINK_SEA),
                deep.unwrapKey().map(k -> k.location().toString()).orElse("?"), deep.is(SinkSeaBiomes.SINK_SEA),
                level.getBlockState(deepPos).is(Blocks.WATER));
        SinkSea.LOGGER.debug(message);
        context.getSource().sendSuccess(() -> Component.literal(message), false);
        return 1;
    }



    /** 半径 8 格内基本全是水，说明是开阔水体。 */


    /** 要求四周 64 格还是沙漠，保证目标是大型沙漠腹地。 */

}
