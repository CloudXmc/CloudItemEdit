/* Derived from AnkiNBT by Ankiw. Modified by xiaota888 for CloudItemEdit, 2026-12-21. GPL-3.0-only. */
package com.clouditemedit.editor;

import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.core.component.DataComponents;

/** 名称和描述的转换与物品组件写入，不依赖客户端窗口。 */
public final class ItemText {
    private ItemText() {}

    public static void rename(ItemStack stack, String value) {
        if (value.isEmpty()) {
            stack.remove(DataComponents.CUSTOM_NAME);
        } else {
            stack.set(DataComponents.CUSTOM_NAME, Component.empty().withStyle(Style.EMPTY.withItalic(false))
                .append(colorCodedToComponent(value)));
        }
    }

    public static boolean setLore(ItemStack stack, List<Component> lines) {
        if (lines.size() > ItemLore.MAX_LINES) return false;
        if (lines.isEmpty()) stack.remove(DataComponents.LORE);
        else stack.set(DataComponents.LORE, new ItemLore(List.copyOf(lines)));
        return true;
    }
    private static final char SECTION = '\u00A7';
    private static final String[] CODES = {
        "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f"
    };

    private static final int[] PALETTE = {
        0xFF000000, 0xFF0000AA, 0xFF00AA00, 0xFF00AAAA, 0xFFAA0000, 0xFFAA00AA, 0xFFFFAA00, 0xFFAAAAAA,
        0xFF555555, 0xFF5555FF, 0xFF55FF55, 0xFF55FFFF, 0xFFFF5555, 0xFFFF55FF, 0xFFFFFF55, 0xFFFFFFFF
    };
    /** Convert a Component back to &-coded string for editing */
    public static String componentToColorCoded(Component comp) {
        StringBuilder sb = new StringBuilder();
        boolean[] firstSegment = {true};
        comp.visit((style, text) -> {
            if (text.isEmpty()) return Optional.empty();
            if (!firstSegment[0]) {
                // Each component segment has a complete style. Reset before reapplying it so
                // disabled color and format flags do not leak into the following segment.
                sb.append("&r");
            }
            TextColor color = style.getColor();
            if (color != null) {
                // Try to match to MC color code
                int rgb = color.getValue();
                boolean found = false;
                for (int i = 0; i < PALETTE.length; i++) {
                    if ((PALETTE[i] & 0xFFFFFF) == (rgb & 0xFFFFFF)) {
                        sb.append('&').append(CODES[i]);
                        found = true;
                        break;
                    }
                }
                if (!found) sb.append("&#").append(String.format("%06x", rgb & 0xFFFFFF));
            }
            if (style.isBold()) sb.append("&l");
            if (style.isItalic()) sb.append("&o");
            if (style.isUnderlined()) sb.append("&n");
            if (style.isStrikethrough()) sb.append("&m");
            if (style.isObfuscated()) sb.append("&k");
            sb.append(text);
            firstSegment[0] = false;
            return Optional.empty();
        }, Style.EMPTY);
        return sb.toString();
    }

    /** Convert &-coded string to Component with proper formatting */
    public static Component colorCodedToComponent(String input) {
        String processed = input;
        MutableComponent result = Component.empty();
        int i = 0;
        Style currentStyle = Style.EMPTY.withItalic(false); // Force non-italic by default

        while (i < processed.length()) {
            if (processed.charAt(i) == '&' && i + 1 < processed.length()) {
                char code = processed.charAt(i + 1);
                // Hex color: &#RRGGBB
                if (code == '#' && i + 8 <= processed.length()) {
                    try {
                        String hex = processed.substring(i + 2, i + 8);
                        int rgb = Integer.parseInt(hex, 16);
                        currentStyle = Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(rgb));
                        i += 8;
                        continue;
                    } catch (Exception ignored) {}
                }
                Style newStyle = applyColorCode(currentStyle, code);
                if (newStyle != null) {
                    currentStyle = newStyle;
                    i += 2;
                    continue;
                }
            }
            // Also handle actual section sign
            if (processed.charAt(i) == SECTION && i + 1 < processed.length()) {
                char code = processed.charAt(i + 1);
                Style newStyle = applyColorCode(currentStyle, code);
                if (newStyle != null) {
                    currentStyle = newStyle;
                    i += 2;
                    continue;
                }
            }
            // Collect plain text until next code
            int start = i;
            // Move at least one character to avoid infinite loop on unrecognized & or section codes
            i++;
            while (i < processed.length() && processed.charAt(i) != '&' && processed.charAt(i) != SECTION) i++;
            result.append(Component.literal(processed.substring(start, i)).withStyle(currentStyle));
        }
        return result;
    }

    private static Style applyColorCode(Style style, char code) {
        return switch (Character.toLowerCase(code)) {
            case '0' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0x000000));
            case '1' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0x0000AA));
            case '2' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0x00AA00));
            case '3' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0x00AAAA));
            case '4' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0xAA0000));
            case '5' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0xAA00AA));
            case '6' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0xFFAA00));
            case '7' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0xAAAAAA));
            case '8' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0x555555));
            case '9' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0x5555FF));
            case 'a' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0x55FF55));
            case 'b' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0x55FFFF));
            case 'c' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0xFF5555));
            case 'd' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0xFF55FF));
            case 'e' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0xFFFF55));
            case 'f' -> Style.EMPTY.withItalic(false).withColor(TextColor.fromRgb(0xFFFFFF));
            case 'k' -> style.withObfuscated(true);
            case 'l' -> style.withBold(true);
            case 'm' -> style.withStrikethrough(true);
            case 'n' -> style.withUnderlined(true);
            case 'o' -> style.withItalic(true);
            case 'r' -> Style.EMPTY.withItalic(false);
            default -> null;
        };
    }

}
