package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class StanceChange extends UiWindow {
    public static final float WIDTH = 349f;
    private final Button stance;
    private final Label stanceLabel;
    private final Label.LabelStyle normalStyle;
    private final Label.LabelStyle currentStyle;
    private Runnable onSelect;
    private Runnable onEnter;
    private Runnable onExit;
    private boolean current;

    public StanceChange(UiBuilder ui) {
        super(ui, WIDTH, 22f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        this.stance = ui.button(this, warSkin, UiWarSkin.Styles.Button.UV_OBJECTIVE_DARKER_BTN, 0f, -1f, UiAnchor.UPPER_LEFT);
        this.stance.setWidth(WIDTH);
        this.stanceLabel = ui.buttonLabel(this.stance, "", FontsSkin.Styles.Label.ARIAL12_BOLD);
        this.normalStyle = ui.font(FontsSkin.Styles.Label.ARIAL12_BOLD);
        this.currentStyle = ui.font(FontsSkin.Styles.Label.ARIAL12_BOLD_YELLOW);
        this.onSelect = () -> {
        };
        this.onEnter = () -> {
        };
        this.onExit = () -> {
        };
        ui.onClick(this.stance, () -> this.onSelect.run());
        ui.onHover(this, () -> this.onEnter.run(), () -> this.onExit.run());
    }

    public void setStance(CharSequence text, boolean current) {
        if (current != this.current) {
            this.current = current;
            this.stanceLabel.setStyle(current ? this.currentStyle : this.normalStyle);
        }
        this.stanceLabel.setText(text);
    }

    public void setOnHover(Runnable onEnter, Runnable onExit) {
        this.onEnter = onEnter;
        this.onExit = onExit;
    }

    public void setOnSelect(Runnable onSelect) {
        this.onSelect = onSelect;
    }
}
