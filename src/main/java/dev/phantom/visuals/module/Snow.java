package dev.phantom.visuals.module;

import dev.phantom.visuals.render.RenderCtx;
import dev.phantom.visuals.render.RenderUtil;
import dev.phantom.visuals.setting.ModeSetting;
import dev.phantom.visuals.setting.NumberSetting;
import dev.phantom.visuals.util.Theme;
import java.util.Random;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_4588;

/** Свои снежинки в мире (рисуются линиями, виден снег и в помещениях). */
public class Snow extends Feature {
    private final NumberSetting amount = add(new NumberSetting("Amount", 50, 1500, 50, 450));
    private final NumberSetting size = add(new NumberSetting("Flake size", 0.05, 0.6, 0.01, 0.2));
    private final NumberSetting fall = add(new NumberSetting("Fall speed", 0.3, 4.0, 0.1, 1.2));
    private final NumberSetting wind = add(new NumberSetting("Wind", 0.0, 3.0, 0.1, 0.5));
    private final NumberSetting area = add(new NumberSetting("Radius (blocks)", 6, 32, 1, 18));
    private final ModeSetting shape = add(new ModeSetting("Shape", "Snowflake", "Snowflake", "Cross", "Dot"));
    private final ModeSetting colorMode = add(new ModeSetting("Color", "White", "White", "Custom", "Rainbow", "Theme"));
    private final NumberSetting hue = add(new NumberSetting("Custom hue", 0, 360, 5, 200));

    private static final int MAX = 1500;
    private final double[] x = new double[MAX], y = new double[MAX], z = new double[MAX];
    private final double[] phase = new double[MAX];
    private final Random rnd = new Random();
    private boolean ready;
    private long last;

    public Snow() {
        super("Snow", "Custom falling snowflakes around you", Category.VISUALS, false);
    }

    @Override
    public void onDisable() {
        ready = false;
    }

    private int color(int i) {
        switch (colorMode.get()) {
            case "Custom":
                return class_3532.method_15369(hue.getF() / 360f, 0.7f, 1f) & 0xFFFFFF;
            case "Rainbow":
                return class_3532.method_15369(((System.currentTimeMillis() % 6000L) / 6000f + i * 0.0013f) % 1f, 0.6f, 1f) & 0xFFFFFF;
            case "Theme":
                return Theme.accent((i % 20) / 40f) & 0xFFFFFF;
            default:
                return 0xFFFFFF;
        }
    }

    private void respawn(int i, double cx, double cy, double cz, boolean anywhere) {
        double r = area.get();
        x[i] = cx + (rnd.nextDouble() * 2 - 1) * r;
        z[i] = cz + (rnd.nextDouble() * 2 - 1) * r;
        y[i] = anywhere ? cy - 4 + rnd.nextDouble() * 16 : cy + 9 + rnd.nextDouble() * 3;
        phase[i] = rnd.nextDouble() * Math.PI * 2;
    }

    @Override
    public void onWorldRender(RenderCtx rc) {
        class_243 cam = rc.cam;
        long now = System.nanoTime();
        double dt = ready ? Math.min(0.1, (now - last) / 1.0e9) : 0;
        last = now;
        if (!ready) {
            for (int i = 0; i < MAX; i++) respawn(i, cam.field_1352, cam.field_1351, cam.field_1350, true);
            ready = true;
        }

        int n = Math.min(MAX, amount.getI());
        double r = area.get();
        double t = now / 1.0e9;
        double s = size.get();
        class_4588 vc = RenderUtil.lines(rc);

        for (int i = 0; i < n; i++) {
            // движение: падение + покачивание + ветер
            y[i] -= fall.get() * dt;
            x[i] += (Math.sin(t * 0.9 + phase[i]) * 0.4 + wind.get()) * dt;
            z[i] += Math.cos(t * 0.7 + phase[i]) * 0.4 * dt;
            if (y[i] < cam.field_1351 - 6 || Math.abs(x[i] - cam.field_1352) > r || Math.abs(z[i] - cam.field_1350) > r) {
                respawn(i, cam.field_1352, cam.field_1351, cam.field_1350, false);
            }

            double dx = x[i] - cam.field_1352, dy = y[i] - cam.field_1351, dz = z[i] - cam.field_1350;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist < 0.8) continue;
            int alpha = (int) (230 * Math.min(1.0, (r * 1.2 - dist) / (r * 0.5)));
            if (alpha < 12) continue;
            int col = Theme.withAlpha(color(i), alpha);

            // плоскость, повёрнутая лицом к камере
            double vx = dx / dist, vy = dy / dist, vz = dz / dist;
            double rx = vz, ry = 0, rz = -vx;                      // right = up × view
            double rl = Math.sqrt(rx * rx + rz * rz);
            if (rl < 1e-4) continue;
            rx /= rl; rz /= rl;
            double ux = vy * rz - vz * ry, uy = vz * rx - vx * rz, uz = vx * ry - vy * rx; // up = view × right

            double spinA = t * 1.2 + phase[i];
            int arms = shape.is("Cross") ? 2 : shape.is("Dot") ? 0 : 3;
            if (arms == 0) {
                RenderUtil.line(rc, vc, new class_243(x[i] - s * 0.15, y[i], z[i]), new class_243(x[i] + s * 0.15, y[i], z[i]), col);
                continue;
            }
            for (int k = 0; k < arms; k++) {
                double a = spinA + k * Math.PI / arms;
                double ca = Math.cos(a) * s, sa = Math.sin(a) * s;
                double ox = rx * ca + ux * sa, oy = ry * ca + uy * sa, oz = rz * ca + uz * sa;
                RenderUtil.line(rc, vc, new class_243(x[i] - ox, y[i] - oy, z[i] - oz), new class_243(x[i] + ox, y[i] + oy, z[i] + oz), col);
                if (shape.is("Snowflake")) {
                    // маленькие веточки на концах лучей
                    double bx = x[i] + ox * 0.6, by = y[i] + oy * 0.6, bz = z[i] + oz * 0.6;
                    double wx = -ux * ca * 0.3 + rx * sa * 0.3, wy = -uy * ca * 0.3 + ry * sa * 0.3, wz = -uz * ca * 0.3 + rz * sa * 0.3;
                    RenderUtil.line(rc, vc, new class_243(bx - wx, by - wy, bz - wz), new class_243(bx + wx, by + wy, bz + wz), col);
                    double cx2 = x[i] - ox * 0.6, cy2 = y[i] - oy * 0.6, cz2 = z[i] - oz * 0.6;
                    RenderUtil.line(rc, vc, new class_243(cx2 - wx, cy2 - wy, cz2 - wz), new class_243(cx2 + wx, cy2 + wy, cz2 + wz), col);
                }
            }
        }
    }
}
