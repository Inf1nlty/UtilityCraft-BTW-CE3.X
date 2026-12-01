package com.inf1nlty.utilitycraft.client.compat;

import com.inf1nlty.utilitycraft.UCConfigs;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.GuiScreen;

@Environment(EnvType.CLIENT)
public final class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<GuiScreen> getModConfigScreenFactory() {
        return parent -> UCConfigs.getInstance().getConfigScreen(parent);
    }
}
