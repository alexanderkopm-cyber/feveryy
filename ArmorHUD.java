package com.fever.visual.module.hud;

import com.fever.visual.module.Category;
import com.fever.visual.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;

public class ArmorHUD extends Module {
    public ArmorHUD() {
        super("ArmorHUD", "Shows armor status", Category.HUD);
        enable();
    }

    public void render(DrawContext context, float tickDelta) {
        if (!isEnabled() || mc.player == null || mc.getWindow() == null) return;

        MatrixStack matrices = context.getMatrices();
        matrices.push();

        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();
        int x = screenWidth / 2 - 90;
        int y = screenHeight - 50;

        for (int i = 3; i >= 0; i--) {
            ItemStack stack = mc.player.getInventory().armor.get(i);
            if (!stack.isEmpty()) {
                context.drawItem(stack, x, y);
                context.drawStackOverlay(mc.textRenderer, stack, x, y);
                y += 20;
            }
        }

        matrices.pop();
    }
}
