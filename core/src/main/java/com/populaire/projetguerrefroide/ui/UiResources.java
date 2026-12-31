package com.populaire.projetguerrefroide.ui;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.ObjectMap;
import com.populaire.projetguerrefroide.configuration.Settings;
import com.monstrous.gdx.webgpu.assets.WgAssetManager;
import com.populaire.projetguerrefroide.audio.AudioContext;
import com.populaire.projetguerrefroide.dao.AudioDao;
import com.populaire.projetguerrefroide.dao.ConfigurationDao;
import com.populaire.projetguerrefroide.dao.LocalisationDao;
import com.populaire.projetguerrefroide.dao.impl.AudioDaoImpl;
import com.populaire.projetguerrefroide.dao.impl.ConfigurationDaoImpl;
import com.populaire.projetguerrefroide.dao.impl.LocalisationDaoImpl;
import com.populaire.projetguerrefroide.configuration.Bookmark;
import com.populaire.projetguerrefroide.configuration.TutorialCategory;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.widget.CursorManager;

import java.util.List;

public class UiResources {
    private static final List<String> LANGUAGES_WITH_OWN_FONTS = List.of("RUSSIAN", "CHINESE", "ARABIC");
    private static final String LANGUAGE_FONTS_SKIN = "generated-skins/fonts/%1$s/%1$s.json";
    private final ConfigurationDao configurationDao;
    private final LocalisationDao localisationDao;
    private final AudioDao audioDao;

    public UiResources() {
        this.configurationDao = new ConfigurationDaoImpl();
        this.localisationDao = new LocalisationDaoImpl();
        this.audioDao = new AudioDaoImpl();
    }

    public UiContext getUiContext() {
        Bookmark bookmark = this.configurationDao.loadBookmark();
        AssetManager assetManager = new WgAssetManager();
        this.loadInitialAssets(assetManager);
        CursorManager cursorManager = new CursorManager();
        Settings settings = this.configurationDao.loadSettings();
        AudioContext audioContext = new AudioContext(settings, this.audioDao.readSongs());
        Skin skinFonts = assetManager.get(Skins.FONTS);
        this.applyLanguageFonts(assetManager, skinFonts, settings.getLanguage());
        return new UiContext(bookmark, assetManager, cursorManager, audioContext, settings, skinFonts);
    }

    private void applyLanguageFonts(AssetManager assetManager, Skin skinFonts, String language) {
        if (!LANGUAGES_WITH_OWN_FONTS.contains(language)) {
            return;
        }

        String languageSkinName = LANGUAGE_FONTS_SKIN.formatted(language.toLowerCase());
        assetManager.load(languageSkinName, Skin.class);
        assetManager.finishLoading();
        Skin languageFonts = assetManager.get(languageSkinName);
        for (ObjectMap.Entry<String, BitmapFont> font : skinFonts.getAll(BitmapFont.class)) {
            if (!languageFonts.has(font.key, BitmapFont.class)) {
                continue;
            }

            BitmapFont languageFont = languageFonts.getFont(font.key);
            for (ObjectMap.Entry<String, LabelStyle> style : skinFonts.getAll(LabelStyle.class)) {
                if (style.value.font == font.value) {
                    style.value.font = languageFont;
                }
            }
        }
    }

    public void loadInitialAssets(AssetManager assetManager) {
        assetManager.load(Skins.UI, Skin.class);
        assetManager.load(Skins.FONTS, Skin.class);
        assetManager.load(Skins.UI_SCROLLBARS, Skin.class);
        assetManager.load(Skins.UI_MAINMENU, Skin.class);
        assetManager.load(Skins.UI_MAINMENU_IG, Skin.class);
        assetManager.load(Skins.UI_NEWGAME, Skin.class);
        assetManager.finishLoading();
    }

    public void loadGameAssets(AssetManager assetManager) {
        assetManager.load(Skins.FLAGS, Skin.class);
        assetManager.load(Skins.PORTRAITS, Skin.class);
        assetManager.load(Skins.UI_POPUP, Skin.class);
        assetManager.load(Skins.UI_TOPBAR, Skin.class);
        assetManager.load(Skins.UI_MINIMAP, Skin.class);
        assetManager.load(Skins.UI_PROVINCE, Skin.class);
        assetManager.load(Skins.UI_ECONOMY, Skin.class);//
        assetManager.load(Skins.UI_POLITICS, Skin.class);
        assetManager.load(Skins.UI_EVENT, Skin.class);
        assetManager.load(Skins.UI_DIPLOMACY, Skin.class);
        assetManager.load(Skins.EVENTS, Skin.class);
        assetManager.load(Skins.UI_LEDGER, Skin.class);
        assetManager.load(Skins.UI_GOTO, Skin.class);
        assetManager.load(Skins.UI_MISSION, Skin.class);
        assetManager.load(Skins.UI_NUCLEAR, Skin.class);
        assetManager.load(Skins.UI_SPYCARD, Skin.class);
        assetManager.load(Skins.UI_MODIFIER, Skin.class);
        assetManager.load(Skins.UI_WAR, Skin.class);
        assetManager.load(Skins.UI_PRODUCTION, Skin.class);
    }

    public void loadMainMenuLocalisation(UiContext uiContext) {
        this.setLanguage(uiContext);
        uiContext.putAllLocalisation(this.localisationDao.readMainMenu());
        uiContext.putAllLocalisation(this.localisationDao.readMainMenuInGame());
        uiContext.putAllLocalisation(this.localisationDao.readLanguage());
        uiContext.putAllLocalisation(this.localisationDao.readCountries());
        uiContext.putAllLocalisation(this.localisationDao.readCredits());
    }

    public void loadNewGameLocalisation(UiContext uiContext) {
        this.setLanguage(uiContext);
        uiContext.putAllLocalisation(this.localisationDao.readNewgame());
        uiContext.putAllLocalisation(this.localisationDao.readBookmark());
        uiContext.putAllLocalisation(this.localisationDao.readOrganisations());
        uiContext.putAllLocalisation(this.localisationDao.readPolitics());
        uiContext.putAllLocalisation(this.localisationDao.readMainMenuInGame());
        uiContext.putAllLocalisation(this.localisationDao.readPopup());
        uiContext.putAllLocalisation(this.localisationDao.readProvinces());
        uiContext.putAllLocalisation(this.localisationDao.readLanguage());
    }

    public void loadGameLocalisation(UiContext uiContext, String[] eventThemes) {
        this.setLanguage(uiContext);
        for (String theme : eventThemes) {
            uiContext.putAllLocalisation(this.localisationDao.readEvents(theme));
        }
        uiContext.putAllLocalisation(this.localisationDao.readPolitics());
        uiContext.putAllLocalisation(this.localisationDao.readMainMenuInGame());
        uiContext.putAllLocalisation(this.localisationDao.readPopup());
        uiContext.putAllLocalisation(this.localisationDao.readProvinces());
        uiContext.putAllLocalisation(this.localisationDao.readRegions());
        uiContext.putAllLocalisation(this.localisationDao.readSeaZones());
        uiContext.putAllLocalisation(this.localisationDao.readUnits());
        uiContext.putAllLocalisation(this.localisationDao.readLanguage());
        uiContext.putAllLocalisation(this.localisationDao.readInterface());
        uiContext.putAllLocalisation(this.localisationDao.readLedger());
        uiContext.putAllLocalisation(this.localisationDao.readEconomy());
        uiContext.putAllLocalisation(this.localisationDao.readOrganisations());
        uiContext.putAllLocalisation(this.localisationDao.readTechnology());
        uiContext.putAllLocalisation(this.localisationDao.readWar());
    }

    private void setLanguage(UiContext uiContext) {
        this.localisationDao.setLanguage(uiContext.getSettings().getLanguage());
    }

    public List<TutorialCategory> loadTutorials() {
        return this.configurationDao.loadTutorials();
    }

    public void saveSettings(Settings settings) {
        this.configurationDao.saveSettings(settings);
    }
}
