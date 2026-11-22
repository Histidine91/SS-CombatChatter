package org.histidine.chatter.utils;

import com.fs.starfarer.api.Global;
import lunalib.lunaSettings.LunaSettings;
import lunalib.lunaSettings.LunaSettingsListener;
import org.apache.log4j.Logger;

import org.histidine.chatter.ChatterConfig;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

public class LunaConfigHelper implements LunaSettingsListener {
	
	public static final String MOD_ID = "chatter";
	public static final String PREFIX = MOD_ID + "_";
	
	public static Logger log = Global.getLogger(LunaConfigHelper.class);

    // runcode exerelin.utilities.LunaConfigHelper.initLunaConfig()
    public static void initLunaConfig() {
        String mid = MOD_ID;
        //List<String> tags = DEFAULT_TAGS;

        addHeader("general");
        addSetting("lowImportanceChatter", "boolean", ChatterConfig.lowImportanceChatter);
		addSetting("allyChatter", "boolean", ChatterConfig.allyChatter);
		addSetting("selfChatter", "boolean", ChatterConfig.selfChatter);
		addSetting("enemyChatter", "boolean", ChatterConfig.enemyChatter);
		addSetting("minMissileOPFractionForChatter", "float", ChatterConfig.minMissileOPFractionForChatter, 0, 1);
		addSetting("minDPFractionForChatter", "float", ChatterConfig.minDPFractionForChatter, 0, 0.25);
		
		addHeader("ui");
		addSetting("chatterBox", "boolean", ChatterConfig.chatterBox);
		addSetting("chatterBoxOfficerMode", "boolean", ChatterConfig.chatterBoxOfficerMode);
		addSetting("boxPortraitSizeMult", "float", Global.getSettings().getFloat("chatter_boxPortraitSizeMult"), 0.5f, 4f);
		addSetting("boxFontSize", "integer", Global.getSettings().getFloat("chatter_boxFontSize"), 8, 32);
		addSetting("floaterFontSize", "integer", Global.getSettings().getFloat("chatter_floaterFontSize"), 12, 48);
		addSetting("fleetIntro", "boolean", ChatterConfig.fleetIntro);
		
		addHeader("characters");		
		addSetting("factionSpecificCharacters", "boolean", ChatterConfig.factionSpecificCharacters);
		addSetting("personalityChanceScaling", "boolean", ChatterConfig.personalityChanceScaling);
		addSetting("genderChanceScaling", "float", ChatterConfig.genderChanceScaling, 1, 5);
		addSetting("restrictAICharacters", "boolean", ChatterConfig.restrictAICharacters);

        // configure disabled tags within Luna
        // not great, the text field doesn't have enough space
        String tabDisallowed = getString("name_disallowedTags");
        addSetting("disallowedTags", "string", tabDisallowed, StringHelper.writeStringCollection(ChatterConfig.disallowedTags));

        LunaSettings.SettingsCreator.refresh(mid);

        try {
            loadConfigFromLuna();
        } catch (NullPointerException npe) {
            // config not created yet I guess, do nothing
        }
        createListener();
    }

    public static void loadConfigFromLuna() {
        ChatterConfig.lowImportanceChatter = (boolean)loadSetting("lowImportanceChatter", "boolean");
		ChatterConfig.allyChatter = (boolean)loadSetting("allyChatter", "boolean");
		ChatterConfig.selfChatter = (boolean)loadSetting("selfChatter", "boolean");
		ChatterConfig.enemyChatter = (boolean)loadSetting("enemyChatter", "boolean");
		ChatterConfig.minMissileOPFractionForChatter = (float)loadSetting("minMissileOPFractionForChatter", "float");
        ChatterConfig.minDPFractionForChatter = (float)loadSetting("minDPFractionForChatter", "float");
		
		ChatterConfig.chatterBox = (boolean)loadSetting("chatterBox", "boolean");
		ChatterConfig.chatterBoxOfficerMode = (boolean)loadSetting("chatterBoxOfficerMode", "boolean");
		ChatterConfig.fleetIntro = (boolean)loadSetting("fleetIntro", "boolean");

		Global.getSettings().setFloat("chatter_boxPortraitSizeMult", (float)loadSetting("boxPortraitSizeMult", "float"));
		Global.getSettings().setFloat("chatter_boxFontSize", (float)(int)loadSetting("boxFontSize", "integer"));
		Global.getSettings().setFloat("chatter_floaterFontSize", (float)(int)loadSetting("floaterFontSize", "integer"));
		
		ChatterConfig.factionSpecificCharacters = (boolean)loadSetting("factionSpecificCharacters", "boolean");
		ChatterConfig.personalityChanceScaling = (boolean)loadSetting("personalityChanceScaling", "boolean");
		ChatterConfig.genderChanceScaling = (float)loadSetting("genderChanceScaling", "float");
		ChatterConfig.restrictAICharacters = (boolean)loadSetting("restrictAICharacters", "boolean");

        /*
        String[] disallowed = ((String)loadSetting("disallowedTags", "string")).split(",");
        ChatterConfig.disallowedTags.clear();
        for (String tag : disallowed) {
            ChatterConfig.disallowedTags.add(tag.trim());
        }
        */
    }

    public static Object loadSetting(String var, String type) {
        String mid = MOD_ID;
		var = PREFIX + var;
        switch (type) {
            case "bool":
            case "boolean":
                return LunaSettings.getBoolean(mid, var);
            case "int":
            case "integer":
            case "key":
                return LunaSettings.getInt(mid, var);
            case "float":
                return (float)(double)LunaSettings.getDouble(mid, var);
            case "double":
                return LunaSettings.getDouble(mid, var);
            case "string":
                return LunaSettings.getString(mid, var);
            default:
                log.error(String.format("Setting %s has invalid type %s", var, type));
        }
        return null;
    }

    public static void addSetting(String var, String type, Object defaultVal) {
        addSetting(var, type, null, defaultVal, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    public static void addSetting(String var, String type, @Nullable String tab, Object defaultVal) {
        addSetting(var, type, tab, defaultVal, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    public static void addSetting(String var, String type, Object defaultVal, double min, double max) {
        addSetting(var, type, null, defaultVal, min, max);
    }

    public static void addSetting(String var, String type, String tab, Object defaultVal, double min, double max) {
        String tooltip = Global.getSettings().getString("chatter_lunaSettings", "tooltip_" + var);
        if (tooltip.startsWith("Missing string:")) {
            tooltip = "";
        }
        String mid = MOD_ID;
        String name = getString("name_" + var);

        if (tab == null) tab = "";
		
		var = PREFIX + var;

        switch (type) {
            case "boolean":
                LunaSettings.SettingsCreator.addBoolean(mid, var, name, tooltip, (boolean)defaultVal, tab);
                break;
            case "int":
            case "integer":
                if (defaultVal instanceof Float) {
                    defaultVal = Math.round((float)defaultVal);
                }
                LunaSettings.SettingsCreator.addInt(mid, var, name, tooltip,
                        (int)defaultVal, (int)Math.round(min), (int)Math.round(max), tab);
                break;
            case "float":
                // fix float -> double conversion causing an unround number
                String floatStr = ((Float)defaultVal).toString();
                LunaSettings.SettingsCreator.addDouble(mid, var, name, tooltip,
                        Double.parseDouble(floatStr), min, max, tab);
                break;
            case "double":
                LunaSettings.SettingsCreator.addDouble(mid, var, name, tooltip,
                        (double)defaultVal, min, max, tab);
                break;
            case "string":
                LunaSettings.SettingsCreator.addString(mid, var, name, tooltip, (String)defaultVal, tab);
                break;
            case "key":
                LunaSettings.SettingsCreator.addKeybind(mid, var, name, tooltip, (int)defaultVal, tab);
            default:
                log.error(String.format("Setting %s has invalid type %s", var, type));
        }
    }

    public static void addHeader(String id) {
        addHeader(id, getString("header_" + id), null);
    }

    public static void addHeader(String id, String title) {
        addHeader(id, title, null);
    }

    public static void addHeader(String id, String title, String tab) {
        if (tab == null) tab = "";
        LunaSettings.SettingsCreator.addHeader(MOD_ID, id, title, tab);
    }

    public static LunaConfigHelper createListener() {
        LunaConfigHelper helper = new LunaConfigHelper();
        //Global.getSector().getListenerManager().addListener(helper, true);
		LunaSettings.INSTANCE.addListener(helper);
		
        return helper;
    }

    @Override
    public void settingsChanged(String modId) {
        if (MOD_ID.equals(modId)) {
            loadConfigFromLuna();
        }
    }

    public static String getString(String id) {
        return StringHelper.getString("chatter_lunaSettings", id);
    }
}
