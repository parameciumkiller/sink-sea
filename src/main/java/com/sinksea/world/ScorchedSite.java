package com.sinksea.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sinksea.registry.ModStructures;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/**
 * 退潮荒漠的地表遗迹结构：**尸骨 / 遗迹残件 / 风蚀高地**。
 *
 * <p>用真正的 {@link Structure} 而不是 Feature：原版成就可以用 {@code location.structures}
 * 做"靠近触发"，{@code /locate structure} 可用，间距/分离/群系限制交给原版的 {@code structure_set}。</p>
 */
public class ScorchedSite extends Structure {
    public static final MapCodec<ScorchedSite> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            Codec.STRING.fieldOf("kind").forGetter(site -> site.kind)
    ).apply(instance, ScorchedSite::new));

    /** "bones" / "ruins" / "mound"。 */
    private final String kind;

    public ScorchedSite(StructureSettings settings, String kind) {
        super(settings);
        this.kind = kind;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        // 结构判定用的是"群系源"（那里永远是 desert），而"退潮荒漠"是我们生成时才涂的，
        // 所以这里用同一套噪声判断这一列到底有没有沉沦海——只在其正上方生成遗址。
        int cx = context.chunkPos().getMinBlockX() + 8;
        int cz = context.chunkPos().getMinBlockZ() + 8;
        double desertness = SinkSeaFeature.shoreMaskAt(context.chunkGenerator().getBiomeSource(),
                context.randomState().sampler(), context.seed(), cx, cz);
        if (desertness <= 0.02D) {
            return Optional.empty();
        }
        return onTopOfChunkCenter(context, Heightmap.Types.WORLD_SURFACE_WG, builder ->
                builder.addPiece(new ScorchedSitePiece(kind, context.chunkPos(), context.random().nextInt(4))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.SCORCHED_SITE_TYPE.get();
    }
}
