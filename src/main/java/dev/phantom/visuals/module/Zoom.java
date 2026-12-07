package dev.phantom.visuals.module;

import dev.phantom.visuals.setting.NumberSetting;
import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;

/** Плавный зум: держишь клавишу (по умолчанию C) — приближает, отпускаешь — плавно возвращает. */
public class Zoom extends Feature {
    private final NumberSetting level = add(new NumberSetting("Zoom level", 1.5, 10.0, 0.5, 4.0));
    private final NumberSetting smooth = add(new NumberSetting("Smoothness", 3, 30, 1, 10));

    private double factor = 1.0;
    private long last = System.nanoTime();

    public Zoom() {
        super("Zoom", "Hold the bound key to zoom in smoothly (default C, change with /bind Zoom <key>)", Category.VISUALS, true);
        this.bind = GLFW.GLFW_KEY_C;
        this.holdBind = true;
    }

    /** Вызывается миксином GameRenderer каждый кадр: возвращает FOV с учётом зума. */
    public double apply(double fov) {
        long now = System.nanoTime();
        double dt = Math.min(0.1, (now - last) / 1.0e9);
        last = now;
        boolean zooming = bindHeld && class_310.method_1551().field_1755 == null;
        double target = zooming ? 1.0 / level.get() : 1.0;
        factor += (target - factor) * Math.min(1.0, dt * smooth.get());
        return Math.abs(factor - 1.0) < 0.0005 ? fov : fov * factor;
    }
}
