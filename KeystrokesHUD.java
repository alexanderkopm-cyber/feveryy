package com.fever.visual.module.hud;

import com.fever.visual.module.Category;
import com.fever.visual.module.Module;
import com.fever.visual.setting.BooleanSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import java.awt.Color;

public class KeystrokesHUD extends Module {
    private final BooleanSetting showMouse = addSetting(new BooleanSetting("ShowMouse", true));
    private float wAnim, aAnim, sAnim, dAnim, lmbAnim, rmbAnim;

    public KeystrokesHUD() {
        super("Keystrokes", "Shows key presses", Category.HUD);
        enable();
    }

    public void render(DrawContext context, float tickDelta) {
        if (!isEnabled() || mc.player == null || mc.options == null || mc.getWindow() == null) return;

        MatrixStack matrices = context.getMatrices();
        matrices.push();

        int x = 10;
        int y = mc.getWindow().getScaledHeight() - 80;
        int size = 20;
        int spacing = 2;

        wAnim = updateAnimation(mc.options.forwardKey.isPressed(), wAnim);
        aAnim = updateAnimation(mc.options.leftKey.isPressed(), aAnim);
        sAnim = updateAnimation(mc.options.backKey.isPressed(), sAnim);
        dAnim = updateAnimation(mc.options.rightKey.isPressed(), dAnim);
        lmbAnim = updateAnimation(mc.options.attackKey.isPressed(), lmbAnim);
        rmbAnim = updateAnimation(mc.options.useKey.isPressed(), rmbAnim);

        drawKey(context, x + size + spacing, y, size, "W", wAnim);
        drawKey(context, x, y + size + spacing, size, "A", aAnim);
        drawKey(context, x + size + spacing, y + size + spacing, size, "S", sAnim);
        drawKey(context, x + (size + spacing) * 2, y + size + spacing, size, "D", dAnim);

        if (showMouse.getValue()) {
            int mouseY = y + (size + spacing) * 2;
            drawKey(context, x, mouseY, size * 2 + spacing, "LMB", lmbAnim);
            drawKey(context, x + size * 2 + spacing * 2, mouseY, size * 2 + spacing, "RMB", rmbAnim);
        }

        matrices.pop();
    }

    private float updateAnimation(boolean pressed, float current) {
        float target = pressed ? 1.0f : 0.0f;
        float speed = 0.2f;
        if (current < target) {
            current = Math.min(target, current + speed);
        } else if (current > target) {
            current = Math.max(target, current - speed);
        }
        return current;
    }

    private void drawKey(DrawContext context, int x, int y, int width, String text, float animation) {
        int height = 20;
        int baseColor = 60;
        int highlight = (int) (80 * animation);
        int r = baseColor + highlight;
        int g = (int) (50 * animation);
        int b = baseColor + highlight + (int) (40 * animation);

        context.fill(x, y, x + width, y + height, new Color(r, g, b, 200).getRGB());
        context.fill(x + 1, y + 1, x + width - 1, y + height - 1, new Color(r + 20, g + 10, b + 20, 150).getRGB());

        int textColor = new Color(200, 100, 255).getRGB();
        int textWidth = mc.textRenderer.getWidth(text);
        context.drawText(mc.textRenderer, text, x + (width - textWidth) / 2, y + (height - 8) / 2, textColor, true);
    }
}
