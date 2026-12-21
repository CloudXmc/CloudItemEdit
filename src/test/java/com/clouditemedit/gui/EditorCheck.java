package com.clouditemedit.gui;

import com.clouditemedit.editor.ItemSave;
import com.clouditemedit.editor.ItemText;
import com.clouditemedit.util.MultiLineTextEditBuffer;
import com.clouditemedit.util.TextEditBuffer;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class EditorCheck {
    private static void check(boolean ok, String field) {
        if (!ok) throw new AssertionError(field);
    }

    public static void main(String[] args) throws Exception {
        var text = new TextEditBuffer("云海");
        text.keyPressed(InputConstants.KEY_A, InputConstants.MOD_CONTROL);
        check(text.selectedText().equals("云海"), "select");
        text.insert("星落");
        text.keyPressed(InputConstants.KEY_BACKSPACE, 0);
        check(text.value().equals("星"), "backspace");
        var lore = new MultiLineTextEditBuffer(List.of("甲", "乙"));
        lore.keyPressed(InputConstants.KEY_UP, 0);
        lore.keyPressed(InputConstants.KEY_HOME, 0);
        lore.keyPressed(InputConstants.KEY_RIGHT, InputConstants.MOD_SHIFT);
        check(lore.selectedText().equals("甲"), "multiline selection");
        lore.keyPressed(InputConstants.KEY_A, InputConstants.MOD_CONTROL);
        lore.insert("第一行\r\n\r\n第三行");
        check(lore.lines().equals(List.of("第一行", "", "第三行")), "paste");
        check(ItemSave.packetSlot(0)==36 && ItemSave.packetSlot(8)==44 && ItemSave.packetSlot(9)==9 &&
              ItemSave.packetSlot(35)==35 && ItemSave.packetSlot(40)==45 && ItemSave.packetSlot(39)==-1, "slot");
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var registries = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        // 离线测试不启动世界数据包，显式提供用于测试的基础组件。
        Items.DIAMOND_SWORD.builtInRegistryHolder().bindComponents(
            net.minecraft.core.component.DataComponentMap.builder()
                .set(DataComponents.MAX_STACK_SIZE, 1).set(DataComponents.MAX_DAMAGE, 1561)
                .set(DataComponents.DAMAGE, 0).set(DataComponents.ITEM_NAME, Component.literal("钻石剑")).build());
        var sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.setDamageValue(31);
        var changed = sword.copy();
        ItemText.rename(changed, "&#23abee&l云海之刃");
        ItemText.setLore(changed, List.of("&6第一行", "", "&b第三行").stream().map(ItemText::colorCodedToComponent).toList());
        check(!sword.has(DataComponents.CUSTOM_NAME), "original");
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        var tag = ItemStack.CODEC.encodeStart(ops, changed).getOrThrow();
        var saved = ItemStack.CODEC.parse(ops, tag).getOrThrow();
        check(saved.getDamageValue()==31 && saved.is(Items.DIAMOND_SWORD), "damage");
        var name = saved.get(DataComponents.CUSTOM_NAME);
        check(name.getString().equals("云海之刃"), "name");
        check("&#23abee&l云海之刃".equals(ItemText.componentToColorCoded(name)), "rgb bold");
        var lines = saved.get(DataComponents.LORE).lines();
        check(lines.size()==3 && lines.get(1).getString().isEmpty() && lines.get(2).getString().equals("第三行"), "lore");
        ItemText.rename(changed, "");
        check(!changed.has(DataComponents.CUSTOM_NAME), "reset");
        check(!ItemText.setLore(changed, java.util.Collections.nCopies(257, Component.literal("a"))), "reject 257 lines");
        check(changed.get(DataComponents.LORE).lines().size()==3, "line limit");
        System.out.println("EditorCheck PASS " + tag);
    }
}
