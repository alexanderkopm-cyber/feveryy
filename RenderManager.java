package com.fever.visual.render;

import com.fever.visual.FeverVisualClient;
import com.fever.visual.module.Module;
import com.fever.visual.module.render.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import java.awt.Color;

public class RenderManager {
    public static void initialize() {
        WorldRenderEvents.AFTER_ENTITIES.register(RenderManager::onWorldRender);
    }

    private static void onWorldRender(WorldRenderContext context) {
        MatrixStack matrices = context.matrixStack();
        Camera camera = context.camera();

        renderTrails(matrices, camera);
        renderHitboxes(context);
        renderJumpCircles(context);
    }

    private static void renderTrails(MatrixStack matrices, Camera camera) {
        Module trailsModule = FeverVisualClient.moduleManager.getModule("Trails").orElse(null);
        if (trailsModule == null || !trailsModule.isEnabled()) return;

        TrailsModule trails = (TrailsModule) trailsModule;
        if (trails.getTrailPoints().size() < 2) return;

        matrices.push();
        Vec3d camPos = camera.getPos();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

        for (int i = 0; i < trails.getTrailPoints().size() - 1; i++) {
            Vec3d point = trails.getTrailPoints().get(i);
            Vec3d nextPoint = trails.getTrailPoints().get(i + 1);

            Color color = trails.isRainbow() ?
                getRainbowColor(i * 10) : new Color(180, 50, 220, 150);

            buffer.vertex((float) point.x, (float) point.y, (float) point.z)
                  .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            buffer.vertex((float) nextPoint.x, (float) nextPoint.y, (float) nextPoint.z)
                  .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        }

        try {
            BuiltBuffer builtBuffer = buffer.end();
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            BufferRenderer.drawWithGlobalProgram(builtBuffer);
            builtBuffer.close();
        } catch (Exception e) {
            // Buffer may be empty
        }

        matrices.pop();
    }

    private static void renderHitboxes(WorldRenderContext context) {
        Module hitboxModule = FeverVisualClient.moduleManager.getModule("Hitbox").orElse(null);
        if (hitboxModule == null || !hitboxModule.isEnabled()) return;

        HitboxModule hitbox = (HitboxModule) hitboxModule;
        MatrixStack matrices = context.matrixStack();
        Camera camera = context.camera();

        matrices.push();
        Vec3d camPos = camera.getPos();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        Color color = new Color(180, 50, 220, 200);

        for (Entity entity : context.world().getEntities()) {
            if (entity == context.client().player) continue;
            if (!(entity instanceof LivingEntity)) continue;

            Box box = entity.getBoundingBox().expand(hitbox.getSize());
            float minX = (float) (box.minX);
            float minY = (float) (box.minY);
            float minZ = (float) (box.minZ);
            float maxX = (float) (box.maxX);
            float maxY = (float) (box.maxY);
            float maxZ = (float) (box.maxZ);

            drawBox(buffer, minX, minY, minZ, maxX, maxY, maxZ, color);
        }

        try {
            BuiltBuffer builtBuffer = buffer.end();
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            BufferRenderer.drawWithGlobalProgram(builtBuffer);
            builtBuffer.close();
        } catch (Exception e) {
            // Buffer may be empty
        }

        matrices.pop();
    }

    private static void renderJumpCircles(WorldRenderContext context) {
        Module jumpCirclesModule = FeverVisualClient.moduleManager.getModule("JumpCircles").orElse(null);
        if (jumpCirclesModule == null || !jumpCirclesModule.isEnabled()) return;

        JumpCirclesModule jumpCircles = (JumpCirclesModule) jumpCirclesModule;
        jumpCircles.cleanup();

        if (jumpCircles.getCircles().isEmpty()) return;

        MatrixStack matrices = context.matrixStack();
        Camera camera = context.camera();

        matrices.push();
        Vec3d camPos = camera.getPos();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        Color color = new Color(180, 50, 220, 100);

        long now = System.currentTimeMillis();
        for (JumpCirclesModule.JumpCircle circle : jumpCircles.getCircles()) {
            float progress = (now - circle.startTime) / (float)(jumpCircles.getDuration() * 1000);
            if (progress >= 1.0f) continue;

            double radius = jumpCircles.shouldExpand() ?
                jumpCircles.getRadius() * (1.0 + progress) : jumpCircles.getRadius();
            int alpha = (int) (color.getAlpha() * (1.0 - progress));

            Vec3d pos = circle.pos;
            buffer.vertex((float) pos.x, (float) pos.y, (float) pos.z)
                  .color(color.getRed(), color.getGreen(), color.getBlue(), alpha);

            for (int i = 0; i <= 36; i++) {
                double angle = Math.toRadians(i * 10);
                float x = (float) (pos.x + Math.cos(angle) * radius);
                float z = (float) (pos.z + Math.sin(angle) * radius);
                buffer.vertex(x, (float) pos.y, z)
                      .color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
            }
        }

        try {
            BuiltBuffer builtBuffer = buffer.end();
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            BufferRenderer.drawWithGlobalProgram(builtBuffer);
            builtBuffer.close();
        } catch (Exception e) {
            // Buffer may be empty
        }

        matrices.pop();
    }

    private static void drawBox(BufferBuilder buffer, float minX, float minY, float minZ,
                                float maxX, float maxY, float maxZ, Color color) {
        int r = color.getRed(), g = color.getGreen(), b = color.getBlue(), a = color.getAlpha();

        buffer.vertex(minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(maxX, minY, minZ).color(r, g, b, a);

        buffer.vertex(maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(maxX, minY, maxZ).color(r, g, b, a);

        buffer.vertex(maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(minX, minY, maxZ).color(r, g, b, a);

        buffer.vertex(minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(minX, minY, minZ).color(r, g, b, a);

        buffer.vertex(minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(maxX, maxY, minZ).color(r, g, b, a);

        buffer.vertex(maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(maxX, maxY, maxZ).color(r, g, b, a);

        buffer.vertex(maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(minX, maxY, maxZ).color(r, g, b, a);

        buffer.vertex(minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(minX, maxY, minZ).color(r, g, b, a);

        buffer.vertex(minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(minX, maxY, minZ).color(r, g, b, a);

        buffer.vertex(maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(maxX, maxY, minZ).color(r, g, b, a);

        buffer.vertex(maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(maxX, maxY, maxZ).color(r, g, b, a);

        buffer.vertex(minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(minX, maxY, maxZ).color(r, g, b, a);
    }

    private static Color getRainbowColor(int offset) {
        float hue = (System.currentTimeMillis() % 3000) / 3000f + offset / 100f;
        return Color.getHSBColor(hue % 1.0f, 0.8f, 0.9f);
    }
}
