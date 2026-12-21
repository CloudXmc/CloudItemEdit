package com.clouditemedit.compat;

import com.clouditemedit.gui.AnkiConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** 由 Mod Menu 按需加载。保留传入的父页面，关闭后返回原来的模组列表。 */
public final class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<AnkiConfigScreen> getModConfigScreenFactory() {
        return AnkiConfigScreen::new;
    }
}
