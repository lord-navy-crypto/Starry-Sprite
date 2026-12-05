package com.linyu.greeter.client;

import com.linyu.greeter.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import com.linyu.greeter.ModParticles;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.minecraft.client.render.BlockRenderLayer;
import com.linyu.greeter.ModBlocks;

public class GreeterClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.putBlock(ModBlocks.STARDUST_BUSH, BlockRenderLayer.CUTOUT);
        EntityRendererRegistry.register(ModEntities.WISP, StardustWispRenderer::new);
        ParticleFactoryRegistry.getInstance().register(ModParticles.STARLIGHT, StarlightParticle.Factory::new);
    }
}
