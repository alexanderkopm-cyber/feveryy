package com.fever.visual.mixin;

import com.fever.visual.FeverVisualClient;
import com.fever.visual.module.Module;
import com.fever.visual.module.render.ViewModelModule;
import com.fever.visual.module.render.SwingAnimationModule;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void onRenderFirstPersonItemHead(float tickDelta, Hand hand, ItemStack stack,
            Object handRenderState, VertexConsumerProvider vertexConsumers, MatrixStack matrices,
            CallbackInfo ci) {
        Module viewModelModule = FeverVisualClient.moduleManager.getModule("ViewModel").orElse(null);
        if (viewModelModule != null && viewModelModule.isEnabled()) {
            ViewModelModule viewModel = (ViewModelModule) viewModelModule;
            matrices.translate(viewModel.getPosX(), viewModel.getPosY(), viewModel.getPosZ());
            matrices.scale(viewModel.getScaleX(), viewModel.getScaleY(), viewModel.getScaleZ());
        }
    }

    @Inject(method = "updateHeldItems", at = @At("HEAD"))
    private void onUpdateHeldItems(CallbackInfo ci) {
        Module swingModule = FeverVisualClient.moduleManager.getModule("SwingAnimation").orElse(null);
        if (swingModule != null && swingModule.isEnabled()) {
            SwingAnimationModule swing = (SwingAnimationModule) swingModule;
            // Модификация скорости анимации через множитель
        }
    }
}
