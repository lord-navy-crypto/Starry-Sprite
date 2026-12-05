package com.linyu.greeter.client;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import com.linyu.greeter.entity.StardustWispEntity;

public class StardustWispModel extends SinglePartEntityModel<StardustWispEntity> {
    private final ModelPart root;
    private final ModelPart wisp;
    private final ModelPart body;
    private final ModelPart tail;

    public StardustWispModel(ModelPart root) {
        this.root = root;
        this.wisp = root.getChild("wisp");
        this.body = this.wisp.getChild("body");
        this.tail = this.wisp.getChild("tail");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData wisp = root.addChild("wisp", ModelPartBuilder.create(),
                ModelTransform.pivot(0.0F, 16.0F, 0.0F));
        wisp.addChild("body",
                ModelPartBuilder.create().uv(0, 0).cuboid(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F, new Dilation(0.0F))
                .uv(21, 0).cuboid(-2.0F, -3.5F, -2.0F, 4.0F, 1.0F, 4.0F, new Dilation(0.0F))
                .uv(38, 0).cuboid(-2.0F, 2.5F, -2.0F, 4.0F, 1.0F, 4.0F, new Dilation(0.0F))
                .uv(55, 0).cuboid(2.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new Dilation(0.0F))
                .uv(0, 11).cuboid(-3.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new Dilation(0.0F))
                .uv(7, 11).cuboid(-1.6F, -1.2F, -2.9F, 1.0F, 1.0F, 0.6F, new Dilation(0.0F))
                .uv(11, 11).cuboid(0.6F, -1.2F, -2.9F, 1.0F, 1.0F, 0.6F, new Dilation(0.0F)),
                ModelTransform.pivot(0.0F, 4.0F, 0.0F));
        wisp.addChild("tail",
                ModelPartBuilder.create().uv(15, 11).cuboid(-1.5F, -2.0F, 2.5F, 3.0F, 3.0F, 2.0F, new Dilation(0.0F))
                .uv(26, 11).cuboid(-1.0F, -1.5F, 4.5F, 2.0F, 2.0F, 2.0F, new Dilation(0.0F))
                .uv(35, 11).cuboid(-0.5F, -1.0F, 6.5F, 1.0F, 1.0F, 1.0F, new Dilation(0.0F)),
                ModelTransform.pivot(0.0F, 4.0F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public ModelPart getPart() { return root; }

    @Override
    public void setAngles(StardustWispEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {

        float phase = animationProgress * 0.12F;
        float floatAmplitude = entity.isSitting() ? 0.35F : (entity.isTamed() ? 1.35F : 1.2F);
        float tailAmplitude = entity.isSitting() ? 0.16F : (entity.isTamed() ? 0.52F : 0.42F);

        // Soft hover, a small body sway, and a more expressive trailing tail.
        this.wisp.pivotY = 16.0F + (float) Math.sin(phase) * floatAmplitude;
        this.body.yaw = (float) Math.sin(phase * 0.65F) * 0.12F;
        this.body.roll = (float) Math.sin(phase) * (entity.isTamed() ? 0.075F : 0.055F);
        this.tail.yaw = (float) Math.sin(phase * 0.9F) * tailAmplitude;
        this.tail.pitch = (float) Math.cos(phase * 0.8F) * (entity.isSitting() ? 0.06F : 0.16F);
    }
}
