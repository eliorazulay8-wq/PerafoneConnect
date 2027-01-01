/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.block.BlockRenderDispatcher
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.client.resources.model.BakedModel
 *  net.minecraft.core.BlockPos
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.level.BlockAndTintGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraftforge.client.RenderTypeHelper
 *  net.minecraftforge.client.model.data.ModelData
 */
package dev.cinebloco.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cinebloco.block.ScreenBlockEntity;
import dev.cinebloco.client.media.MediaManager;
import dev.cinebloco.screen.ScreenGeometry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.RenderTypeHelper;
import net.minecraftforge.client.model.data.ModelData;

final class TvCorpo {
    private TvCorpo() {
    }

    static void render(ScreenBlockEntity be, PoseStack pose, MultiBufferSource buffers) {
        Level level = be.m_58904_();
        if (level == null) {
            return;
        }
        BlockState state = be.m_58900_();
        BlockRenderDispatcher br = Minecraft.m_91087_().m_91289_();
        BakedModel model = br.m_110910_(state);
        BlockPos pos = be.m_58899_();
        float k = ScreenGeometry.escala(be.type(), MediaManager.runtime(be).settings());
        long seed = state.m_60726_(pos);
        pose.m_85836_();
        if (Math.abs(k - 1.0f) > 1.0E-4f) {
            pose.m_85837_(0.5, 0.0, 0.5);
            pose.m_85841_(k, k, k);
            pose.m_85837_(-0.5, 0.0, -0.5);
        }
        for (RenderType rt : model.getRenderTypes(state, RandomSource.m_216335_((long)seed), ModelData.EMPTY)) {
            br.m_110937_().tesselateBlock((BlockAndTintGetter)level, model, state, pos, pose, buffers.m_6299_(RenderTypeHelper.getMovingBlockRenderType((RenderType)rt)), false, RandomSource.m_216327_(), seed, OverlayTexture.f_118083_, ModelData.EMPTY, rt);
        }
        pose.m_85849_();
    }
}

