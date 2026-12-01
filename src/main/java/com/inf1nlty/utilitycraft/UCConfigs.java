package com.inf1nlty.utilitycraft;

import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.config.ConfigTab;
import fi.dy.masa.malilib.config.SimpleConfigs;
import fi.dy.masa.malilib.config.options.ConfigBase;
import fi.dy.masa.malilib.config.options.ConfigBoolean;

import java.util.List;

public final class UCConfigs extends SimpleConfigs {

    public static final ConfigBoolean RAPIER_ATTACK_SOUND = new ConfigBoolean("utilitycraft.rapierAttackSound", false, "config.comment.utilitycraft.rapierAttackSound");
    public static final ConfigBoolean SABER_ATTACK_SOUND = new ConfigBoolean("utilitycraft.saberAttackSound", false, "config.comment.utilitycraft.saberAttackSound");
    public static final ConfigBoolean NUNCHAKU_ATTACK_SOUND = new ConfigBoolean("utilitycraft.nunchakuAttackSound", false, "config.comment.utilitycraft.nunchakuAttackSound");

    private static final List<ConfigBase<?>> ALL = List.of(RAPIER_ATTACK_SOUND, SABER_ATTACK_SOUND, NUNCHAKU_ATTACK_SOUND);
    private static final List<ConfigTab> TABS = List.of(new ConfigTab("misc", ALL));
    private static final UCConfigs INSTANCE = new UCConfigs();

    private UCConfigs() {
        super("utilitycraft", null, ALL);
    }

    public static UCConfigs getInstance() {
        return INSTANCE;
    }

    public static void initialize() {
        INSTANCE.load();
        ConfigManager.getInstance().registerConfig(INSTANCE);
    }

    @Override
    public List<ConfigTab> getConfigTabs() {
        return TABS;
    }

    public static boolean isSoundEnabled(String sound) {
        if (sound.startsWith("utilitycraft:weapon.sweep")) {
            return SABER_ATTACK_SOUND.getBooleanValue();
        }
        if (sound.startsWith("utilitycraft:weapon.rapier")) {
            return RAPIER_ATTACK_SOUND.getBooleanValue();
        }
        return !sound.equals("utilitycraft:weapon.nunchaku") || NUNCHAKU_ATTACK_SOUND.getBooleanValue();
    }
}
