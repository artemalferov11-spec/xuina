package dev.phantom.visuals.module;

import dev.phantom.visuals.setting.BoolSetting;
import dev.phantom.visuals.setting.ModeSetting;
import dev.phantom.visuals.setting.NumberSetting;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_746;

/** Бьёт сам, когда прицел наведён на цель (без поворота камеры — это делает AimAssist). */
public class TriggerBot extends Feature {
    private final NumberSetting range = add(new NumberSetting("Range", 2.0, 6.0, 0.1, 3.0));
    private final ModeSetting targets = add(new ModeSetting("Targets", "Visible only", "Visible only", "Through walls"));
    private final BoolSetting critsOnly = add(new BoolSetting("Crits only", false));
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", false));

    public TriggerBot() {
        super("TriggerBot", "Attacks automatically when your crosshair is on a target", Category.COMBAT, false);
    }

    /** Расстояние до пересечения луча с хитбоксом сущности или -1. */
    static double rayHit(class_243 eye, double dx, double dy, double dz, class_1297 e, double reach) {
        double hw = e.method_17681() / 2.0;
        double minX = e.method_23317() - hw, maxX = e.method_23317() + hw;
        double minY = e.method_23318(), maxY = e.method_23318() + e.method_17682();
        double minZ = e.method_23321() - hw, maxZ = e.method_23321() + hw;
        double tmin = 0, tmax = reach;
        double[] o = {eye.field_1352, eye.field_1351, eye.field_1350};
        double[] d = {dx, dy, dz};
        double[] lo = {minX, minY, minZ};
        double[] hi = {maxX, maxY, maxZ};
        for (int i = 0; i < 3; i++) {
            if (Math.abs(d[i]) < 1.0e-9) {
                if (o[i] < lo[i] || o[i] > hi[i]) return -1;
            } else {
                double t1 = (lo[i] - o[i]) / d[i], t2 = (hi[i] - o[i]) / d[i];
                if (t1 > t2) { double tmp = t1; t1 = t2; t2 = tmp; }
                tmin = Math.max(tmin, t1);
                tmax = Math.min(tmax, t2);
                if (tmin > tmax) return -1;
            }
        }
        return tmin;
    }

    @Override
    public void onTick(class_310 mc) {
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null || mc.field_1761 == null || mc.field_1755 != null) return;
        if (p.method_7261(0.5f) < 1.0f) return;
        if (critsOnly.get() && !KillAura.canCrit(p)) return;

        double yaw = Math.toRadians(FreeLook.active ? FreeLook.yaw : p.method_36454());
        double pitch = Math.toRadians(FreeLook.active ? FreeLook.pitch : p.method_36455());
        double dx = -Math.sin(yaw) * Math.cos(pitch), dy = -Math.sin(pitch), dz = Math.cos(yaw) * Math.cos(pitch);
        class_243 eye = p.method_5836(1.0f);

        class_1309 best = null;
        double bestT = Double.MAX_VALUE;
        for (class_1297 e : mc.field_1687.method_18112()) {
            if (e == p || !(e instanceof class_1309 le) || e instanceof class_1531) continue;
            if (le.method_6032() <= 0f) continue;
            if (!(e instanceof class_1657 ? players.get() : mobs.get())) continue;
            double t = rayHit(eye, dx, dy, dz, e, range.get());
            if (t < 0 || t >= bestT) continue;
            if (targets.is("Visible only") && !p.method_6057(le)) continue;
            best = le;
            bestT = t;
        }
        if (best == null) return;

        mc.field_1761.method_2918(p, best);
        p.method_6104(class_1268.field_5808);
    }
}
