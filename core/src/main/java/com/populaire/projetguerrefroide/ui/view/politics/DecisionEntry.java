package com.populaire.projetguerrefroide.ui.view.politics;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiPoliticsSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class DecisionEntry extends UiWindow {
    private static final float WIDTH = 303f;
    private static final float HEIGHT = 33f;
    private static final float NAME_X = 7f;
    private static final float NAME_Y = 10f;
    private static final float NAME_WIDTH = 258f;
    private static final float NAME_HEIGHT = 18f;
    private static final float SELECT_X = 271f;
    private static final float SELECT_Y = 6f;
    private final Image background;
    private final Label name;
    private final Button selectButton;
    private final Label.LabelStyle possibleStyle;
    private final Label.LabelStyle blockedStyle;
    private Runnable onSelect;

    public DecisionEntry(UiBuilder ui) {
        super(ui, WIDTH, HEIGHT);
        Skin politicsSkin = ui.skin(Skins.UI_POLITICS);
        this.background = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.BG_DECISION_ENTRY, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_BLUE, NAME_X, NAME_Y, NAME_WIDTH, NAME_HEIGHT, Align.left, UiAnchor.UPPER_LEFT);
        this.name.setEllipsis(true);
        this.name.setTouchable(Touchable.disabled);
        this.selectButton = ui.button(this, politicsSkin, UiPoliticsSkin.Styles.Button.BUTTON_POLITICS_DECISION_BTN, SELECT_X, SELECT_Y, UiAnchor.UPPER_LEFT);
        this.possibleStyle = ui.font(FontsSkin.Styles.Label.JOCKEY_14_BLUE);
        this.blockedStyle = ui.font(FontsSkin.Styles.Label.JOCKEY_14_DARK);
        ui.onClick(this.selectButton, () -> {
            if (this.onSelect != null) {
                this.onSelect.run();
            }
        });
    }

    public void setOnSelect(Runnable onSelect) {
        this.onSelect = onSelect;
    }

    public void setDecision(CharSequence name, boolean possible) {
        Label.LabelStyle style = possible ? this.possibleStyle : this.blockedStyle;
        if (this.name.getStyle() != style) {
            this.name.setStyle(style);
        }
        this.name.setText(name);
        this.selectButton.setVisible(possible);
    }
}
