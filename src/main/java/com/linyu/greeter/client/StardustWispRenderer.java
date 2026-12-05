package com.linyu.greeter.client;

import com.linyu.greeter.entity.StardustWispEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class StardustWispRenderer extends MobEntityRenderer<StardustWispEntity, StardustWispModel> {
    private static final Identifier TEXTURE = Identifier.of("linyu-greeter", "textures/entity/stardust_wisp.png");

    public StardustWispRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new StardustWispModel(StardustWispModel.getTexturedModelData().createModel()), 0.4F);
    }

    @Override
    public Identifier getTexture(StardustWispEntity entity) {
        return TEXTURE;
    }
}
