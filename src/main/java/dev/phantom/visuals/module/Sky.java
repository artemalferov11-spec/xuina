package dev.phantom.visuals.module;

import dev.phantom.visuals.setting.ModeSetting;
import dev.phantom.visuals.setting.NumberSetting;
import net.minecraft.class_243;
import net.minecraft.class_3532;

/** Свой цвет неба (только у тебя на экране). Читается миксином ClientWorldMixin. */
public class Sky extends Feature {
    private final ModeSetting mode = add(new ModeSetting("Mode", "Custom", "Custom", "Rainbow", "Theme", "Winter", "Sunset", "Night", "Toxic"));
    private final NumberSetting hue = add(new NumberSetting("Hue", 0, 360, 5, 280));
    private final NumberSetting sat = add(new NumberSetting("Saturation", 0, 100, 5, 60));
    private final NumberSetting bri = add(new NumberSetting("Brightness", 0, 100, 5, 85));

    public Sky() {
        super("Sky", "Change the color of the sky", Category.VISUALS, false);
    }

    private static class_243 hsv(float h, float s, float v) {
        int rgb = class_3532.method_15369(h, s, v);
        return new class_243(((rgb >> 16) & 255) / 255.0, ((rgb >> 8) & 255) / 255.0, (rgb & 255) / 255.0);
    }

    public class_243 color() {
        switch (mode.get()) {
            case "Winter":
                return hsv(0.56f, 0.18f, 0.97f);     // морозный бело-голубой
            case "Sunset":
                return hsv(0.04f, 0.70f, 0.95f);
            case "Night":
                return hsv(0.66f, 0.85f, 0.18f);
            case "Toxic":
                return hsv(0.30f, 0.80f, 0.85f);
            case "Rainbow":
                return hsv((System.currentTimeMillis() % 10000L) / 10000f, sat.getF() / 100f, bri.getF() / 100f);
            case "Theme":
                return hsv(ModuleManager.THEME.rainbow.get()
                        ? (System.currentTimeMillis() % 8000L) / 8000f
                        : ModuleManager.THEME.hue.getF() / 360f, sat.getF() / 100f, bri.getF() / 100f);
            default:
                return hsv(hue.getF() / 360f, sat.getF() / 100f, bri.getF() / 100f);
        }
    }
}
