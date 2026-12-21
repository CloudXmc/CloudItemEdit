/* Derived from AnkiNBT by Ankiw. Modified by xiaota888 for CloudItemEdit, 2026-12-21. GPL-3.0-only. */
package com.clouditemedit.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** 26.3 的 SDL 文本输入以对象管理焦点。只释放本编辑器申请的焦点。 */
public final class ImeSupport {
    private static final Object INPUT_OWNER = new Object();
    private static Screen editor;
    private static boolean overlay;

    private ImeSupport() {}

    public static boolean isAnkiScreen(Screen screen) {
        return screen != null && screen.getClass().getPackageName().equals(ImeSupport.class.getPackageName());
    }

    public static void screenOpened(Screen screen) {
        if (!isAnkiScreen(screen)) return;
        editor = screen;
        updateCursorArea(screen.width / 2.0, screen.height / 2.0);
    }

    public static void screenRemoved(Screen screen) {
        if (screen == editor) {
            editor = null;
            updateFocus();
        }
    }

    public static void overlayOpened() {
        overlay = true;
        updateFocus();
    }

    public static void overlayClosed() {
        overlay = false;
        updateFocus();
    }

    private static void updateFocus() {
        Minecraft.getInstance().textInputManager().onTextInputFocusChange(INPUT_OWNER, overlay || editor != null);
    }

    public static void updateCursorArea(double mouseX, double mouseY) {
        if (!overlay && editor == null) return;
        updateFocus();
        Minecraft client = Minecraft.getInstance();
        int x = Math.max(0, (int) Math.round(mouseX));
        int y = Math.max(0, (int) Math.round(mouseY));
        client.textInputManager().setTextInputArea(x, y, x + 2, y + Math.max(12, client.font.lineHeight + 4));
    }
}
