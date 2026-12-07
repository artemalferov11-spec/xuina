package dev.phantom.visuals.module;

import dev.phantom.visuals.setting.BoolSetting;
import dev.phantom.visuals.setting.NumberSetting;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_746;

/** Открыл сундук — предметы сами перекладываются тебе в инвентарь. */
public class ChestStealer extends Feature {
    private final NumberSetting delay = add(new NumberSetting("Delay (ticks)", 0, 10, 1, 1));
    private final BoolSetting autoClose = add(new BoolSetting("Auto close", true));

    private class_437 lastScreen;
    private int timer;
    private final Map<Integer, Integer> tries = new HashMap<>();

    public ChestStealer() {
        super("ChestStealer", "Automatically takes all items out of an opened chest", Category.UTILITY, false);
    }

    @Override
    public void onTick(class_310 mc) {
        class_746 p = mc.field_1724;
        if (p == null || mc.field_1761 == null || !(mc.field_1755 instanceof net.minecraft.client.gui.screen.ingame.GenericContainerScreen)) {
            lastScreen = null;
            return;
        }
        if (mc.field_1755 != lastScreen) {
            lastScreen = mc.field_1755;
            tries.clear();
            timer = 2;                     // дать сундуку полностью открыться
        }
        if (timer > 0) {
            timer--;
            return;
        }

        ScreenHandler handler = p.currentScreenHandler;
        int container = handler.slots.size() - 36;       // последние 36 слотов — твой инвентарь
        if (container <= 0) return;

        boolean anyLeft = false;
        for (int i = 0; i < container; i++) {
            if (handler.slots.get(i).getStack().isEmpty()) continue;
            if (tries.getOrDefault(i, 0) >= 2) continue;       // не лезет (инвентарь полон) — пропускаем
            anyLeft = true;
            tries.merge(i, 1, Integer::sum);
            mc.field_1761.clickSlot(handler.syncId, i, 0, SlotActionType.QUICK_MOVE, p);   // shift-клик
            timer = delay.getI();
            return;
        }
        if (!anyLeft && autoClose.get()) mc.field_1755.close();
    }
}
