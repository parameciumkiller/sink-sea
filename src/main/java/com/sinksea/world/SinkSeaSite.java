package com.sinksea.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sinksea.registry.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * 沉沦海海底遗址结构：**沉没灯塔 / 水下森林**。
 *
 * <p>定位门用的是和内容生成**完全相同**的条件（归属区块 + 水深/岩壁），
 * 所以 {@code /locate} 报的位置一定有东西，成就的 {@code location.structures} 也落得准。</p>
 */
public class SinkSeaSite extends Structure {
    public static final MapCodec<SinkSeaSite> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            Codec.STRING.fieldOf("kind").forGetter(site -> site.kind)
    ).apply(instance, SinkSeaSite::new));

    /** "lighthouse" / "grove"。 */
    private final String kind;

    public SinkSeaSite(StructureSettings settings, String kind) {
        super(settings);
        this.kind = kind;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int chunkX = context.chunkPos().x;
        int chunkZ = context.chunkPos().z;
        long seed = context.seed();
        int minY = context.heightAccessor().getMinBuildHeight();

        if ("grove".equals(kind)) {
            if (!SeaGrove.isOwnerChunk(seed, chunkX, chunkZ)) {
                return Optional.empty();
            }
            int[] site = SeaGrove.siteOf(seed, chunkX, chunkZ,
                    context.chunkGenerator().getBiomeSource(), context.randomState().sampler());
            if (site == null) {
                return Optional.empty();
            }
            // 洞口稍往里，处于洞室高度上
            BlockPos mouth = new BlockPos(site[0] + site[2] * 2, site[4] + 3, site[1] + site[3] * 2);
            return Optional.of(new GenerationStub(mouth,
                    builder -> builder.addPiece(new SinkSeaSitePiece("grove", mouth.getX(), mouth.getZ()))));
        }

        // 灯塔
        if (!LighthouseBuilder.isLighthouseChunk(seed, chunkX, chunkZ)) {
            return Optional.empty();
        }
        int cx = context.chunkPos().getMinBlockX() + 8;
        int cz = context.chunkPos().getMinBlockZ() + 8;
        double mask = SinkSeaFeature.shoreMaskAt(context.chunkGenerator().getBiomeSource(),
                context.randomState().sampler(), seed, cx, cz);
        if (mask <= 0.01D) {
            return Optional.empty();
        }
        int terrainTop = context.chunkGenerator().getBaseHeight(cx, cz, Heightmap.Types.OCEAN_FLOOR_WG,
                context.heightAccessor(), context.randomState());
        SinkSeaShape.Column column = SinkSeaShape.column(seed, cx, cz, mask, terrainTop, minY);
        if (!column.hasSea() || column.waterDepth() < 30) {
            return Optional.empty();
        }
        BlockPos pos = new BlockPos(cx, column.waterBottom() + 3, cz);
        return Optional.of(new GenerationStub(pos,
                builder -> builder.addPiece(new SinkSeaSitePiece("lighthouse", cx, cz))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.SINK_SEA_SITE_TYPE.get();
    }
}
