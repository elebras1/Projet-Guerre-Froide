package com.populaire.projetguerrefroide.ui.view.modifier;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiModifierSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProvinceSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSpycardSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class ModifierWindow extends UiWindow {
    private final Image modifierBg;
    private final Label modifierLabel;
    private final UiList<ModifierEntry> modifierList;
    private final Button closeButton;
    private final Label closeLabel;
    private final Button closeButton2;
    private final Button sortBtnName;
    private final Button sortBtnGoalsLeft;
    private final Button sortBtnPercentCompleted;
    private Runnable onClose;

    public ModifierWindow(UiBuilder ui) {
        super(ui, 1000f, 1000f);
        this.onClose = () -> {
        };
        Skin modifierSkin = ui.skin(Skins.UI_MODIFIER);
        Skin spycardSkin = ui.skin(Skins.UI_SPYCARD);
        Skin provinceSkin = ui.skin(Skins.UI_PROVINCE);
        this.modifierBg = ui.image(this, modifierSkin, UiModifierSkin.Drawables.MODIFIER_BG, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.modifierLabel = ui.label(this, "MODIFIERS_ACHIEVMENTS", FontsSkin.Styles.Label.JOCKEY_18_BLUE, 10f, 15f, 500f, 32f, Align.top, UiAnchor.UPPER_LEFT);
        this.modifierList = ui.list(this, 16f, 70f, 486f, 500f, UiAnchor.UPPER_LEFT, 2f, 0f, 0f, ModifierEntry::new);
        this.closeButton = ui.button(this, spycardSkin, UiSpycardSkin.Styles.Button.SPY_BTN_RED_BTN, 180f, 577f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.closeButton, Input.Keys.ESCAPE);
        ui.onClick(this.closeButton, () -> this.onClose.run());
        this.closeLabel = ui.label(this, "CLOSE", FontsSkin.Styles.Label.JOCKEY_16_GLOW_RED, 6f, 587f, 500f, 32f, Align.top, UiAnchor.UPPER_LEFT);
        this.closeButton2 = ui.button(this, provinceSkin, UiProvinceSkin.Styles.Button.CLOSE_BTN_SMALL_BTN, 504f, 12f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, this.closeButton2, Input.Keys.ESCAPE);
        ui.onClick(this.closeButton2, () -> this.onClose.run());
        this.sortBtnName = ui.button(this, modifierSkin, UiModifierSkin.Styles.Button.MODIFIER_SORT_BTN_NAME_COMPLETED_BTN, 12f, 38f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.sortBtnName, "NAME", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.sortBtnGoalsLeft = ui.button(this, modifierSkin, UiModifierSkin.Styles.Button.MODIFIER_SORT_BTN_NAME_COMPLETED_BTN, 178f, 38f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.sortBtnGoalsLeft, "MODIFIER_WINDOW_GOALS_LEFT", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.sortBtnPercentCompleted = ui.button(this, modifierSkin, UiModifierSkin.Styles.Button.MODIFIER_SORT_BTN_CLOSE_COMPLETING_BTN, 344f, 38f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.sortBtnPercentCompleted, "MODIFIER_WINDOW_PERCENT_COMPLETED", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.sortBtnName.setVisible(false);
        this.sortBtnGoalsLeft.setVisible(false);
        this.sortBtnPercentCompleted.setVisible(false);
    }

    public UiList<ModifierEntry> modifiers() {
        return this.modifierList;
    }

    public void onClose(Runnable onClose) {
        this.onClose = onClose;
    }
}
