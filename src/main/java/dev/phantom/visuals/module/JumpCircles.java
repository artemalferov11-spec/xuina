package dev.phantom.visuals.module;

import dev.phantom.visuals.render.RenderCtx;
import dev.phantom.visuals.render.RenderUtil;
import dev.phantom.visuals.setting.ModeSetting;
import dev.phantom.visuals.setting.NumberSetting;
import dev.phantom.visuals.util.Theme;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4588;
import net.minecraft.class_746;

/** Кастомные эффекты под ногами при прыжке: Disc / Ring / Star / Snowflake. */
public class JumpCircles extends Feature {
    private final ModeSetting style = add(new ModeSetting("Style", "Disc", "Disc", "Ring", "Star", "Snowflake"));
    private final ModeSetting colorMode = add(new ModeSetting("Color", "Theme", "Theme", "Custom", "Rainbow"));
    private final NumberSetting hue = add(new NumberSetting("Custom hue", 0, 360, 5, 200));
    private final NumberSetting radius = add(new NumberSetting("Radius", 0.5, 4.0, 0.1, 1.6));
    private final NumberSetting duration = add(new NumberSetting("Duration (ms)", 300, 3000, 100, 900));
    private final NumberSetting spin = add(new NumberSetting("Spin speed", 0, 6, 0.5, 2));

    private static final class Circle {
        final double x, y, z;
        final long start;
        Circle(double x, double y, double z, long start) {
            this.x = x; this.y = y; this.z = z; this.start = start;
        }
    }

    private final List<Circle> circles = new ArrayList<>();
    private boolean wasOnGround;

    public JumpCircles() {
        super("JumpCircles", "Custom effects under your feet when you jump", Category.VISUALS, false);
    }

    @Override
    public void onDisable() {
        circles.clear();
    }

    @Override
    public void onTick(class_310 mc) {
        class_746 p = mc.field_1724;
        if (p == null) return;
        boolean ground = p.method_24828();
        if (wasOnGround && !ground && p.method_18798().field_1351 > 0.0) {
            circles.add(new Circle(p.method_23317(), p.method_23318() + 0.02, p.method_23321(), System.currentTimeMillis()));
        }
        wasOnGround = ground;
    }

    /** Цвет без альфы; k — сдвиг по градиенту 0..1. */
    private int color(float k) {
        switch (colorMode.get()) {
            case "Custom":
                return class_3532.method_15369(hue.getF() / 360f, 0.75f, 1f) & 0xFFFFFF;
            case "Rainbow":
                return class_3532.method_15369(((System.currentTimeMillis() % 3000L) / 3000f + k * 0.3f) % 1f, 0.7f, 1f) & 0xFFFFFF;
            default:
                return Theme.accent(k * 0.5f) & 0xFFFFFF;
        }
    }

    private static class_243 at(Circle c, double a, double r, double lift) {
        return new class_243(c.x + Math.cos(a) * r, c.y + lift, c.z + Math.sin(a) * r);
    }

    private void ring(RenderCtx rc, class_4588 vc, Circle c, double r, double rot, int argb, int seg, double lift) {
        class_243 prev = null;
        for (int i = 0; i <= seg; i++) {
            class_243 cur = at(c, rot + i * (Math.PI * 2.0 / seg), r, lift);
            if (prev != null) RenderUtil.line(rc, vc, prev, cur, argb);
            prev = cur;
        }
    }

    private void disc(RenderCtx rc, class_4588 vc, Circle c, double r, double rot, float fade) {
        for (int i = 1; i <= 5; i++) {
            float k = i / 5f;
            ring(rc, vc, c, r * (0.35 + 0.65 * k), rot, Theme.withAlpha(color(k), (int) (255 * fade * (0.15f + 0.55f * k * k))), 48, 0);
        }
        int edge = Theme.withAlpha(color(0.5f), (int) (255 * fade));
        ring(rc, vc, c, r, rot, edge, 64, 0);
        ring(rc, vc, c, r * 1.04, rot, Theme.withAlpha(edge, ((edge >>> 24) & 255) / 2), 64, 0);
        for (int i = 0; i < 8; i++) {
            double a = rot * 1.5 + i * (Math.PI / 4);
            RenderUtil.line(rc, vc, at(c, a, r * 0.35, 0), at(c, a, r * 0.92, 0), Theme.withAlpha(color(0.25f), (int) (170 * fade)));
        }
    }

    private void star(RenderCtx rc, class_4588 vc, Circle c, double r, double rot, float fade) {
        int pts = 6;
        int col = Theme.withAlpha(color(0.2f), (int) (255 * fade));
        class_243 prev = null, first = null;
        for (int i = 0; i < pts * 2; i++) {
            class_243 cur = at(c, rot + i * (Math.PI / pts), (i & 1) == 0 ? r : r * 0.45, 0);
            if (first == null) first = cur;
            if (prev != null) RenderUtil.line(rc, vc, prev, cur, col);
            prev = cur;
        }
        RenderUtil.line(rc, vc, prev, first, col);
        ring(rc, vc, c, r * 0.45, -rot, Theme.withAlpha(color(0.7f), (int) (180 * fade)), 32, 0);
        ring(rc, vc, c, r * 1.05, rot, Theme.withAlpha(color(0.5f), (int) (110 * fade)), 48, 0);
    }

    private void snowflake(RenderCtx rc, class_4588 vc, Circle c, double r, double rot, float fade) {
        int col = Theme.withAlpha(color(0.1f), (int) (255 * fade));
        int col2 = Theme.withAlpha(color(0.6f), (int) (200 * fade));
        for (int i = 0; i < 6; i++) {
            double a = rot + i * (Math.PI / 3);
            RenderUtil.line(rc, vc, at(c, 0, 0, 0), at(c, a, r, 0), col);
            for (double f : new double[]{0.45, 0.72}) {
                double bx = c.x + Math.cos(a) * r * f, bz = c.z + Math.sin(a) * r * f;
                double len = r * (f < 0.5 ? 0.28 : 0.2);
                for (int s = -1; s <= 1; s += 2) {
                    double ba = a + s * Math.PI / 3;
                    RenderUtil.line(rc, vc, new class_243(bx, c.y, bz),
                            new class_243(bx + Math.cos(ba) * len, c.y, bz + Math.sin(ba) * len), col2);
                }
            }
        }
        ring(rc, vc, c, r * 0.18, -rot, col2, 16, 0);
    }

    @Override
    public void onWorldRender(RenderCtx rc) {
        if (circles.isEmpty()) return;
        long now = System.currentTimeMillis();
        long dur = (long) duration.get();
        class_4588 vc = RenderUtil.lines(rc);
        circles.removeIf(c -> now - c.start > dur);
        for (Circle c : circles) {
            float t = (now - c.start) / (float) dur;
            float ease = 1f - (float) Math.pow(1f - t, 3);
            float fade = (1f - t) * (1f - t * 0.5f);
            double r = radius.get() * ease;
            double rot = t * spin.get();
            switch (style.get()) {
                case "Ring":
                    ring(rc, vc, c, r, rot, Theme.withAlpha(color(0f), (int) (255 * fade)), 64, 0);
                    ring(rc, vc, c, r * 0.94, rot, Theme.withAlpha(color(0.4f), (int) (200 * fade)), 64, 0);
                    ring(rc, vc, c, r * 0.88, rot, Theme.withAlpha(color(0.8f), (int) (120 * fade)), 64, 0);
                    break;
                case "Star":
                    star(rc, vc, c, r, rot, fade);
                    break;
                case "Snowflake":
                    snowflake(rc, vc, c, r, rot, fade);
                    break;
                default:
                    disc(rc, vc, c, r, rot, fade);
            }
        }
    }
}
