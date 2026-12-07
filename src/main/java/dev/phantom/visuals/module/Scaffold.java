package dev.phantom.visuals.module;

import dev.phantom.visuals.setting.NumberSetting;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_746;

/** Сам ставит блок под ногами, когда под тобой пустота. Блоки берёт из хотбара. */
public class Scaffold extends Feature {
    private final NumberSetting delay = add(new NumberSetting("Delay (ticks)", 0, 5, 1, 0));
    private final NumberSetting minDrop = add(new NumberSetting("Min drop (blocks)", 1, 6, 1, 2));

    private int timer;
    private int prevSlot = -1;
    private int idle;

    public Scaffold() {
        super("Scaffold", "Places blocks under you when you are over a gap or void (do not use while flying)", Category.MOVEMENT, false);
    }

    @Override
    public void onDisable() {
        restoreSlot(class_310.method_1551().field_1724);
    }

    private void restoreSlot(class_746 p) {
        if (p != null && prevSlot >= 0) p.method_31548().field_7545 = prevSlot;
        prevSlot = -1;
    }

    private static boolean air(class_310 mc, int x, int y, int z) {
        return mc.field_1687.method_8320(new class_2338(x, y, z)).method_26215();
    }

    @Override
    public void onTick(class_310 mc) {
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1687 == null || mc.field_1761 == null) return;
        if (mc.field_1755 != null) return;
        if (timer > 0) timer--;

        int x = (int) Math.floor(p.method_23317());
        int y = (int) Math.floor(p.method_23318()) - 1;
        int z = (int) Math.floor(p.method_23321());

        boolean needed = air(mc, x, y, z);
        if (needed) {
            // Над пустотой считаем, только если под целевой клеткой ещё minDrop клеток воздуха
            for (int i = 1; i < minDrop.getI() && needed; i++) needed = air(mc, x, y - i, z);
        }
        if (!needed || p.method_18798().field_1351 > 0.1) {
            if (++idle > 3) restoreSlot(p);
            return;
        }
        idle = 0;
        if (timer > 0) return;

        // опорный блок рядом с целевой клеткой: снизу, затем по сторонам
        int[][] dirs = {{0, -1, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}};
        class_2350[] faces = {class_2350.field_11036, class_2350.field_11039, class_2350.field_11034,
                class_2350.field_11043, class_2350.field_11035};
        for (int i = 0; i < dirs.length; i++) {
            int nx = x + dirs[i][0], ny = y + dirs[i][1], nz = z + dirs[i][2];
            if (air(mc, nx, ny, nz)) continue;

            int slot = findBlockSlot(p);
            if (slot < 0) return;
            if (prevSlot < 0) prevSlot = p.method_31548().field_7545;
            p.method_31548().field_7545 = slot;

            // точка клика — центр грани опорного блока, обращённой к целевой клетке
            double hx = nx + 0.5 - dirs[i][0] * 0.5;
            double hy = ny + 0.5 - dirs[i][1] * 0.5;
            double hz = nz + 0.5 - dirs[i][2] * 0.5;
            class_3965 hit = new class_3965(new class_243(hx, hy, hz), faces[i], new class_2338(nx, ny, nz), false);
            mc.field_1761.method_2896(p, class_1268.field_5808, hit);
            p.method_6104(class_1268.field_5808);
            timer = delay.getI();
            return;
        }
    }

    private static int findBlockSlot(class_746 p) {
        for (int i = 0; i < 9; i++) {
            class_1799 st = p.method_31548().method_5438(i);
            if (!st.method_7960() && st.getItem() instanceof net.minecraft.item.BlockItem) return i;
        }
        return -1;
    }
}
