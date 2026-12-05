package com.populaire.projetguerrefroide.ui.view.modifier;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiModifierSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class ModifierEntry extends UiWindow {
    private final Image modifierEntryBg;
    private final Image modifierStrip;
    private final Image picOverlay1;
    private final Image picOverlay2;
    private final Label modifierName;
    private final Label modifierEffect;
    private final Image modifierInfo;
    private final Image modifierProgressOverlay;
    private final Label modifierStatus;

    public ModifierEntry(UiBuilder ui) {
        super(ui, 500f, 99f);
        Skin modifierSkin = ui.skin(Skins.UI_MODIFIER);
        this.modifierEntryBg = ui.image(this, modifierSkin, UiModifierSkin.Drawables.MODIFIER_ENTRY_BG, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.modifierStrip = ui.image(this, modifierSkin, UiModifierSkin.Drawables.MODIFIER_STRIP, 6f, 6f, UiAnchor.UPPER_LEFT);
        this.picOverlay1 = ui.image(this, modifierSkin, UiModifierSkin.Drawables.MODIFIER_PIC_OVERLAY_1, 6f, 6f, UiAnchor.UPPER_LEFT);
        this.picOverlay2 = ui.image(this, modifierSkin, UiModifierSkin.Drawables.MODIFIER_PIC_OVERLAY_2, 6f, 6f, UiAnchor.UPPER_LEFT);
        this.modifierName = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 69f, 12f, 300f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.modifierEffect = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 72f, 36f, 300f, 100f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.modifierInfo = ui.image(this, modifierSkin, UiModifierSkin.Drawables.MODIFIER_INFO, 406f, 7f, UiAnchor.UPPER_LEFT);
        this.modifierProgressOverlay = ui.image(this, modifierSkin, UiModifierSkin.Drawables.MODIFIER_PROGRESS_OVERLAY, 449f, 7f, UiAnchor.UPPER_LEFT);
        this.modifierStatus = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 386f, 14f, 70f, 20f, Align.top, UiAnchor.UPPER_LEFT);
    }

    public void setText(CharSequence name, CharSequence effect, CharSequence status) {
        this.modifierName.setText(name);
        this.modifierEffect.setText(effect);
        this.modifierStatus.setText(status);
    }
}
