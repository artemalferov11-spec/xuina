package dev.phantom.visuals.module;

import dev.phantom.visuals.setting.BoolSetting;
import dev.phantom.visuals.setting.ModeSetting;
import dev.phantom.visuals.setting.NumberSetting;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_746;
import org.lwjgl.glfw.GLFW;

/** Плавно подводит прицел к ближайшей к нему цели в поле зрения. */
public class AimAssist extends Feature {
    private final NumberSetting range = add(new NumberSetting("Range", 2.0, 8.0, 0.1, 5.0));
    private final NumberSetting fov = add(new NumberSetting("FOV (degrees)", 10, 180, 5, 70));
    private final NumberSetting speed = add(new NumberSetting("Speed (deg/tick)", 1, 30, 1, 6));
    private final BoolSetting vertical = add(new BoolSetting("Vertical aim", true));
    private final BoolSetting onlyClick = add(new BoolSetting("Only while holding LMB", true));
    private final ModeSetting targets = add(new ModeSetting("Targets", "Visible only", "Visible only", "Through walls"));
    private final BoolSetting players = add(new BoolSetting("Players", true));
    private final BoolSetting mobs = add(new BoolSetting("Mobs", false));

    public AimAssist() {
        super("AimAssist", "Smoothly pulls your aim toward the nearest target in your FOV", Category.COMBAT, false);
    }

    private static float wrap(float a) {
        a = a % 360f;
        if (a >= 180f) a -= 360f;
        if (a < -180f) a += 360f;
        return a;
    }

    @Override
    public void onTick(class_310 mc) {
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null || mc.field_1755 != null) return;
        if (FreeCam.active || FreeLook.active) return;
        if (onlyClick.get()
                && GLFW.glfwGetMouseButton(mc.method_22683().method_4490(), GLFW.GLFW_MOUSE_BUTTON_LEFT) != GLFW.GLFW_PRESS) return;

        class_243 eye = p.method_5836(1.0f);
        float curYaw = p.method_36454(), curPitch = p.method_36455();
        double r2 = range.get() * range.get();

        float bestYaw = 0, bestPitch = 0, bestDiff = Float.MAX_VALUE;
        boolean found = false;
        for (class_1297 e : mc.field_1687.method_18112()) {
            if (e == p || !(e instanceof class_1309 le) || e instanceof class_1531) continue;
            if (le.method_6032() <= 0f) continue;
            if (!(e instanceof class_1657 ? players.get() : mobs.get())) continue;
            if (p.method_5858(le) > r2) continue;
            if (targets.is("Visible only") && !p.method_6057(le)) continue;

            double tx = le.method_23317() - eye.field_1352;
            double ty = le.method_23318() + le.method_17682() * 0.65 - eye.field_1351;
            double tz = le.method_23321() - eye.field_1350;
            float wantYaw = (float) (Math.toDegrees(Math.atan2(tz, tx)) - 90.0);
            float wantPitch = (float) -Math.toDegrees(Math.atan2(ty, Math.sqrt(tx * tx + tz * tz)));
            float dYaw = wrap(wantYaw - curYaw), dPitch = wantPitch - curPitch;
            float diff = (float) Math.sqrt(dYaw * dYaw + dPitch * dPitch);
            if (Math.abs(dYaw) > fov.getF() / 2f || diff >= bestDiff) continue;
            bestDiff = diff;
            bestYaw = wantYaw;
            bestPitch = wantPitch;
            found = true;
        }
        if (!found) return;

        float s = speed.getF();
        float dYaw = wrap(bestYaw - curYaw);
        p.setYaw(curYaw + Math.max(-s, Math.min(s, dYaw)));
        if (vertical.get()) {
            float dPitch = bestPitch - curPitch;
            p.setPitch(Math.max(-90f, Math.min(90f, curPitch + Math.max(-s, Math.min(s, dPitch)))));
        }
    }
}
