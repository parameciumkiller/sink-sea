package com.sinksea.client;

import com.sinksea.SinkSea;
import com.sinksea.entity.GlowJelly;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * 月华水母渲染器：半透明的伞盖 + 自发光层（黑暗里只看到光点）。
 */
public class GlowJellyRenderer extends MobRenderer<GlowJelly, GlowJellyModel<GlowJelly>> {
    private static final ResourceLocation TEXTURE = SinkSea.id("textures/entity/glow_jelly.png");
    private static final ResourceLocation GLOW = SinkSea.id("textures/entity/glow_jelly_glow.png");

    public GlowJellyRenderer(EntityRendererProvider.Context context) {
        super(context, new GlowJellyModel<>(context.bakeLayer(GlowJellyModel.LAYER)), 0.25F);
        this.addLayer(new GlowLayer<>(this, GLOW));
    }

    @Override
    public ResourceLocation getTextureLocation(GlowJelly entity) {
        return TEXTURE;
    }

    @Override
    protected RenderType getRenderType(GlowJelly entity, boolean bodyVisible, boolean translucent, boolean glowing) {
        // 伞盖半透明，看起来像凝胶
        return RenderType.entityTranslucent(TEXTURE);
    }
}
