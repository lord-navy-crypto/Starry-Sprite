package com.linyu.greeter.client;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModel;

public class StardustWispModel extends EntityModel<StardustWispRenderState> {
    private final ModelPart tail;

    public StardustWispModel(ModelPart root) {
        super(root);
        this.tail = root.getChild("wisp").getChild("tail");
    }

    @Override
    public void setAngles(StardustWispRenderState state) {
        super.setAngles(state);
        float t = state.animTime;
        this.tail.yaw = (float) Math.sin(t * 0.20F) * 0.32F;
        this.tail.roll = (float) Math.sin(t * 0.20F + 0.9F) * 0.09F;
        this.tail.pitch = 0.1F + (float) Math.sin(t * 0.13F) * 0.07F;
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData wisp = root.addChild("wisp", ModelPartBuilder.create(),
                ModelTransform.origin(0.0F, 16.0F, 0.0F));
        wisp.addChild("body",
				ModelPartBuilder.create().uv(0, 0).cuboid(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F, new Dilation(0.0F))
				.uv(21, 0).cuboid(-2.0F, -3.5F, -2.0F, 4.0F, 1.0F, 4.0F, new Dilation(0.0F))
				.uv(38, 0).cuboid(-2.0F, 2.5F, -2.0F, 4.0F, 1.0F, 4.0F, new Dilation(0.0F))
				.uv(55, 0).cuboid(2.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new Dilation(0.0F))
				.uv(0, 11).cuboid(-3.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new Dilation(0.0F))
				.uv(7, 11).cuboid(-1.7F, -1.6F, -3.0F, 1.2F, 1.5F, 0.6F, new Dilation(0.0F))
				.uv(11, 11).cuboid(0.5F, -1.6F, -3.0F, 1.2F, 1.5F, 0.6F, new Dilation(0.0F)),
                ModelTransform.origin(0.0F, 4.0F, 0.0F));
        wisp.addChild("tail",
				ModelPartBuilder.create().uv(15, 11).cuboid(-1.5F, -2.0F, 2.5F, 3.0F, 3.0F, 2.0F, new Dilation(0.0F))
				.uv(26, 11).cuboid(-1.0F, -1.5F, 4.5F, 2.0F, 2.0F, 2.0F, new Dilation(0.0F))
				.uv(35, 11).cuboid(-0.5F, -1.0F, 6.5F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F)),
                ModelTransform.origin(0.0F, 5.0F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }
}
