package com.fever.visual.module.render;

import com.fever.visual.module.Category;
import com.fever.visual.module.Module;
import com.fever.visual.setting.NumberSetting;
import com.fever.visual.setting.BooleanSetting;
import net.minecraft.util.math.Vec3d;
import java.util.ArrayList;
import java.util.List;

public class JumpCirclesModule extends Module {
    private final NumberSetting radius = addSetting(new NumberSetting("Radius", 1.0, 0.5, 3.0, 0.1));
    private final NumberSetting duration = addSetting(new NumberSetting("Duration", 1.0, 0.5, 3.0, 0.1));
    private final BooleanSetting expand = addSetting(new BooleanSetting("Expand", true));

    private List<JumpCircle> circles = new ArrayList<>();

    public JumpCirclesModule() {
        super("JumpCircles", "Shows circles on jump", Category.RENDER);
    }

    public void addCircle(Vec3d pos) {
        circles.add(new JumpCircle(pos, System.currentTimeMillis()));
    }

    public List<JumpCircle> getCircles() { return circles; }
    public double getRadius() { return radius.getValue(); }
    public double getDuration() { return duration.getValue(); }
    public boolean shouldExpand() { return expand.getValue(); }

    public void cleanup() {
        long now = System.currentTimeMillis();
        circles.removeIf(c -> now - c.startTime > (long)(duration.getValue() * 1000));
    }

    public static class JumpCircle {
        public final Vec3d pos;
        public final long startTime;

        public JumpCircle(Vec3d pos, long startTime) {
            this.pos = pos;
            this.startTime = startTime;
        }
    }
}
