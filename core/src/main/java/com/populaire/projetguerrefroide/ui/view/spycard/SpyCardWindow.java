package com.populaire.projetguerrefroide.ui.view.spycard;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSpycardSkin;
import com.populaire.projetguerrefroide.ui.widget.OverlappingBox;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class SpyCardWindow extends UiWindow {
    private final Image spyPlate;
    private final Label spycardTitle;
    private final Button buy;
    private final Label buyLabel;
    private final Button cancel;
    private final Label cancelLabel;
    private final OverlappingBox cardsBox;
    private final SatelliteWindow satelliteWindow;
    private Runnable onClose;

    public SpyCardWindow(UiBuilder ui) {
        super(ui, 665f, 662f);
        this.onClose = () -> {
        };
        Skin spycardSkin = ui.skin(Skins.UI_SPYCARD);
        this.spyPlate = ui.image(this, spycardSkin, UiSpycardSkin.Drawables.BG_SPIES, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.spycardTitle = ui.label(this, "SPYCARD_TITLE", FontsSkin.Styles.Label.JOCKEY_18, 0f, 15f, 548f, 64f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.buy = ui.button(this, spycardSkin, UiSpycardSkin.Styles.Button.SPY_BTN_BLUE_BTN, 111f, 580f, UiAnchor.UPPER_LEFT);
        this.buyLabel = ui.label(this, "BUY", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 57f, 590f, 260f, 64f, Align.top, UiAnchor.UPPER_LEFT);
        this.cancel = ui.button(this, spycardSkin, UiSpycardSkin.Styles.Button.SPY_BTN_RED_BTN, 275f, 580f, UiAnchor.UPPER_LEFT);
        ui.onClick(this.cancel, () -> this.onClose.run());
        this.cancelLabel = ui.label(this, "CLOSE", FontsSkin.Styles.Label.JOCKEY_16_GLOW_RED, 218f, 590f, 260f, 64f, Align.top, UiAnchor.UPPER_LEFT);
        this.cardsBox = ui.overlappingBox(this, 16f, 49f, 540f, 600f, 1f, false, UiAnchor.UPPER_LEFT);
        this.cardsBox.setTouchable(Touchable.childrenOnly);
        this.satelliteWindow = ui.add(this, new SatelliteWindow(ui), 0f, 394f, UiAnchor.UPPER_LEFT);
        this.satelliteWindow.setVisible(true);
    }

    public void onClose(Runnable onClose) {
        this.onClose = onClose;
    }
}
