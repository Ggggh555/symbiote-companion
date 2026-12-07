package com.haitham.symbiote.client;

import com.haitham.symbiote.SymbioteMod;
import com.haitham.symbiote.entity.SymbioteEntity;
import net.minecraft.client.model.SpiderModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Placeholder look: a vanilla spider model with a hand-generated symbiote texture.
 * Replace assets/symbiote/textures/entity/symbiote.png (64x32, spider layout) with
 * real artwork and nothing else needs to change.
 */
public class SymbioteRenderer extends MobRenderer<SymbioteEntity, SpiderModel<SymbioteEntity>> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(SymbioteMod.MODID, "textures/entity/symbiote.png");

    public SymbioteRenderer(EntityRendererProvider.Context context) {
        super(context, new SpiderModel<>(context.bakeLayer(ModelLayers.SPIDER)), 0.7F);
    }

    @Override
    public ResourceLocation getTextureLocation(SymbioteEntity entity) {
        return TEXTURE;
    }
}
