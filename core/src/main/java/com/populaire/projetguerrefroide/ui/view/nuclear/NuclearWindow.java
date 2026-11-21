package com.populaire.projetguerrefroide.ui.view.nuclear;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiEconomySkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiNuclearSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class NuclearWindow extends UiWindow {
    private final Image background;
    private final Button btnAbort;
    private final Button automateCheckbox;
    private final Button btnLaunch;
    private final Button btnGlobalSelect;
    private final Button btnCountrySelect;
    private final Button btnRegionSelect;
    private final Button btnProvinceSelect;
    private final Button btnTargetlist;
    private final Button btnMissionlist;
    private final Button btnTargetEco;
    private final Button btnTargetMil;
    private final Button btnTargetAll;
    private final Image iconPadBlue;
    private final Image iconPadRed;
    private final Button btnCover;
    private final Button btnCoverOpen;
    private final Button warheadsNuke;
    private final Label warheadsText;
    private final Label warheadsTextMax;
    private final Image siloNuke;
    private final Label siloText;
    private final Label siloTextMax;
    private final Image subNuke;
    private final Label subText;
    private final Label subTextMax;
    private final Image planeNuke;
    private final Label planeText;
    private final Label planeTextMax;
    private final Slider warheadsScrollbar;
    private final Slider siloScrollbar;
    private final Slider subScrollbar;
    private final Slider planeScrollbar;
    private final UiList<AttackerListEntry> attackersListbox;
    private Runnable onClose;
    private Runnable onToggleTargetList;

    public NuclearWindow(UiBuilder ui) {
        super(ui, 548f, 143f);
        this.onClose = () -> {
        };
        this.onToggleTargetList = () -> {
        };
        Skin nuclearSkin = ui.skin(Skins.UI_NUCLEAR);
        Skin economySkin = ui.skin(Skins.UI_ECONOMY);
        this.background = ui.image(this, nuclearSkin, UiNuclearSkin.Drawables.NUCLEAR_WINDOW, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.btnAbort = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.PANEL_CLOSE_BTN, 478f, 16f, UiAnchor.UPPER_LEFT);
        ui.onClick(this.btnAbort, () -> this.onClose.run());
        this.automateCheckbox = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_AI_TGL, 17f, 18f, UiAnchor.UPPER_LEFT);
        this.btnLaunch = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.NUCLEAR_LAUNCH_BTN, 401f, 62f, UiAnchor.UPPER_LEFT);
        this.btnGlobalSelect = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.NUCLEAR_SELECT_GLOBAL_TGL, 52f, 16f, UiAnchor.UPPER_LEFT);
        this.btnCountrySelect = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.ICON_SEL_COUNTRY_TGL, 85f, 16f, UiAnchor.UPPER_LEFT);
        this.btnRegionSelect = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.ICON_SEL_REGION_TGL, 118f, 16f, UiAnchor.UPPER_LEFT);
        this.btnProvinceSelect = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.ICON_SEL_PROVINCE_TGL, 151f, 16f, UiAnchor.UPPER_LEFT);
        ButtonGroup<Button> scopes = new ButtonGroup<>(this.btnGlobalSelect, this.btnCountrySelect, this.btnRegionSelect, this.btnProvinceSelect);
        scopes.setMinCheckCount(1);
        scopes.setMaxCheckCount(1);
        this.btnGlobalSelect.setChecked(true);
        this.btnTargetlist = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.BTN_TARGETLIST_BTN, 211f, 16f, UiAnchor.UPPER_LEFT);
        ui.onClick(this.btnTargetlist, () -> this.onToggleTargetList.run());
        this.btnMissionlist = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.BTN_MISSIONLIST_BTN, 244f, 16f, UiAnchor.UPPER_LEFT);
        ui.onClick(this.btnMissionlist, () -> this.onToggleTargetList.run());
        this.btnTargetEco = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.NUCLEAR_TARGET_ECO_TGL, 280f, 16f, UiAnchor.UPPER_LEFT);
        this.btnTargetMil = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.NUCLEAR_TARGET_MIL_TGL, 313f, 16f, UiAnchor.UPPER_LEFT);
        this.btnTargetAll = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.NUCLEAR_TARGET_ALL_TGL, 346f, 16f, UiAnchor.UPPER_LEFT);
        ButtonGroup<Button> targets = new ButtonGroup<>(this.btnTargetEco, this.btnTargetMil, this.btnTargetAll);
        targets.setMinCheckCount(1);
        targets.setMaxCheckCount(1);
        this.btnTargetAll.setChecked(true);
        this.iconPadBlue = ui.image(this, nuclearSkin, UiNuclearSkin.Drawables.SWITCH_LED_BLUE, 390f, 60f, UiAnchor.UPPER_LEFT);
        this.iconPadRed = ui.image(this, nuclearSkin, UiNuclearSkin.Drawables.SWITCH_LED_RED, 390f, 128f, UiAnchor.UPPER_LEFT);
        this.btnCover = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.PANEL_COVER_BTN, 366f, 31f, UiAnchor.UPPER_LEFT);
        this.btnCoverOpen = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.PANEL_COVER_OPEN_BTN, 366f, -47f, UiAnchor.UPPER_LEFT);
        this.btnCoverOpen.setVisible(false);
        ui.onClick(this.btnCover, () -> {
            this.btnCover.setVisible(false);
            this.btnCoverOpen.setVisible(true);
        });
        ui.onClick(this.btnCoverOpen, () -> {
            this.btnCoverOpen.setVisible(false);
            this.btnCover.setVisible(true);
        });
        this.warheadsNuke = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.WARHEADS_NUKE_BTN, 24f, 54f, UiAnchor.UPPER_LEFT);
        this.warheadsText = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14, 46f, 60f, 45f, 50f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.warheadsTextMax = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14, 234f, 60f, 60f, 50f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.siloNuke = ui.image(this, nuclearSkin, UiNuclearSkin.Drawables.SILO_NUKE, 26f, 77f, UiAnchor.UPPER_LEFT);
        this.siloText = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14, 46f, 85f, 45f, 50f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.siloTextMax = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14, 234f, 85f, 60f, 50f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.subNuke = ui.image(this, nuclearSkin, UiNuclearSkin.Drawables.SUB_NUKE, 25f, 99f, UiAnchor.UPPER_LEFT);
        this.subText = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14, 46f, 109f, 45f, 50f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.subTextMax = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14, 234f, 109f, 60f, 50f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.planeNuke = ui.image(this, nuclearSkin, UiNuclearSkin.Drawables.PLANE_NUKE, 28f, 127f, UiAnchor.UPPER_LEFT);
        this.planeText = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14, 46f, 133f, 45f, 50f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.planeTextMax = ui.label(this, "0", FontsSkin.Styles.Label.JOCKEY_14, 234f, 133f, 60f, 50f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.warheadsScrollbar = ui.slider(this, 101f, 50f, 165f, 16f, UiAnchor.UPPER_LEFT, 0f, 0f, 1f, 0f);
        this.siloScrollbar = ui.slider(this, 101f, 77f, 165f, 16f, UiAnchor.UPPER_LEFT, 0f, 0f, 1f, 0f);
        this.subScrollbar = ui.slider(this, 101f, 103f, 165f, 16f, UiAnchor.UPPER_LEFT, 0f, 0f, 1f, 0f);
        this.planeScrollbar = ui.slider(this, 101f, 128f, 165f, 16f, UiAnchor.UPPER_LEFT, 0f, 0f, 1f, 0f);
        this.warheadsScrollbar.setVisible(false);
        this.siloScrollbar.setVisible(false);
        this.subScrollbar.setVisible(false);
        this.planeScrollbar.setVisible(false);
        this.attackersListbox = ui.list(this, 300f, 40f, 60f, 110f, UiAnchor.UPPER_LEFT, 1f, 1f, 1f, AttackerListEntry::new);
    }

    public void onClose(Runnable onClose) {
        this.onClose = onClose;
    }

    public void onToggleTargetList(Runnable onToggleTargetList) {
        this.onToggleTargetList = onToggleTargetList;
    }
}
