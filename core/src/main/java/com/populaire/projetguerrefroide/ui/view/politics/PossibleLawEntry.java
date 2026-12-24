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

public class PossibleLawEntry extends UiWindow {
    private static final float WIDTH = 605f;
    private static final float TEXT_X = 14f;
    private static final float TEXT_TOP = 31f;
    private static final float TEXT_WIDTH = WIDTH - TEXT_X - 50f;
    private static final float LINE_GAP = 3f;
    private static final float BOTTOM = 10f;
    private static final float MIN_HEIGHT = 92f;
    private Runnable onSelect;
    private final Image currentIndicator;
    private final Image possibleIndicator;
    private final Label name;
    private final Label description;
    private final Label effect;
    private final Label support;
    private final Label state;
    private final Button infoButton;
    private final Button selectButton;
    private final Label.LabelStyle stateStyle;
    private final Label.LabelStyle blockedStyle;

    public PossibleLawEntry(UiBuilder ui) {
        super(ui, WIDTH, MIN_HEIGHT);
        Skin politicsSkin = ui.skin(Skins.UI_POLITICS);
        this.currentIndicator = ui.ninePatch(this, politicsSkin, UiPoliticsSkin.Drawables.BG_SELECTED_LAW, 12, 40, 30, 12, 0f, 0f, WIDTH, MIN_HEIGHT, UiAnchor.UPPER_LEFT);
        this.possibleIndicator = ui.ninePatch(this, politicsSkin, UiPoliticsSkin.Drawables.BG_LAW, 12, 40, 30, 12, 0f, 0f, WIDTH, MIN_HEIGHT, UiAnchor.UPPER_LEFT);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_16_PAPER, 62f, 9f, WIDTH - 124f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.description = this.textLabel(FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.effect = this.textLabel(FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.support = this.textLabel(FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.state = this.textLabel(FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.stateStyle = ui.font(FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.blockedStyle = ui.font(FontsSkin.Styles.Label.ARIAL12_RED);
        this.infoButton = ui.button(this, politicsSkin, UiPoliticsSkin.Styles.Button.POLICY_INFO_BTN, WIDTH - 9f, 0f, UiAnchor.UPPER_LEFT);
        this.selectButton = ui.button(this, politicsSkin, UiPoliticsSkin.Styles.Button.BUTTON_POLITICS_DECISION_BTN, WIDTH - 37f, 32f, UiAnchor.UPPER_LEFT);
        this.infoButton.setVisible(false);
        ui.onClick(this.selectButton, () -> this.onSelect.run());
    }

    private Label textLabel(String font) {
        Label label = new Label("", this.ui.font(font));
        label.setWrap(true);
        label.setAlignment(Align.topLeft);
        label.setWidth(TEXT_WIDTH);
        label.setTouchable(Touchable.disabled);
        this.addActor(label);
        return label;
    }

    public void setOnSelect(Runnable onSelect) {
        this.onSelect = onSelect;
    }

    public void setLaw(CharSequence name, CharSequence description, CharSequence effect, CharSequence support, CharSequence state, boolean current, boolean enactable, boolean blocked) {
        this.name.setText(name);
        this.description.setText(description);
        this.effect.setText(effect);
        this.support.setText(support);
        Label.LabelStyle style = blocked ? this.blockedStyle : this.stateStyle;
        if (this.state.getStyle() != style) {
            this.state.setStyle(style);
        }
        this.state.setText(state);
        this.currentIndicator.setVisible(current);
        this.possibleIndicator.setVisible(!current);
        this.selectButton.setVisible(enactable);
        float height = TEXT_TOP;
        height += this.description.getPrefHeight() + LINE_GAP;
        height += this.effect.getPrefHeight() + LINE_GAP;
        height += this.support.getPrefHeight() + LINE_GAP;
        height += this.state.getPrefHeight() + BOTTOM;
        height = Math.max(MIN_HEIGHT, (float) Math.ceil(height));
        if (height != this.getHeight()) {
            this.setHeight(height);
            this.currentIndicator.setHeight(height);
            this.possibleIndicator.setHeight(height);
            this.invalidateHierarchy();
        } else {
            this.invalidate();
        }
    }

    @Override
    public void layout() {
        super.layout();
        float top = TEXT_TOP;
        top = this.place(this.description, top);
        top = this.place(this.effect, top);
        top = this.place(this.support, top);
        this.place(this.state, top);
    }

    private float place(Label label, float top) {
        float height = label.getPrefHeight();
        label.setBounds(TEXT_X, this.getHeight() - top - height, TEXT_WIDTH, height);
        return top + height + LINE_GAP;
    }
}
