package com.gourdanium.client;

import com.gourdanium.Gourdanium;
import com.gourdanium.entity.GourdianEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import net.minecraft.resources.Identifier;

public class GourdianRenderer extends MobRenderer<GourdianEntity, IronGolemRenderState, GourdianModel> {
    private static final Identifier TEX = Identifier.fromNamespaceAndPath(Gourdanium.MOD_ID, "textures/entity/gourdian.png");

    public GourdianRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GourdianModel(ctx.bakeLayer(GourdianModel.LAYER_LOCATION)), 0.85F);
    }

    @Override
    public IronGolemRenderState createRenderState() {
        return new IronGolemRenderState();
    }

    @Override
    public void extractRenderState(GourdianEntity entity, IronGolemRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.attackTicksRemaining = entity.getAttackAnimationTick() > 0 ? entity.getAttackAnimationTick() - partialTick : 0.0F;
    }

    @Override
    public Identifier getTextureLocation(IronGolemRenderState state) {
        return TEX;
    }
}
