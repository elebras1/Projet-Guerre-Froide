package com.populaire.projetguerrefroide.ui.view.event;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class EventText extends UiWindow {
    private static final float WIDTH = 420f;
    private final Label text;

    public EventText(UiBuilder ui) {
        super(ui, WIDTH, 20f);
        this.text = new Label("", ui.font(FontsSkin.Styles.Label.COURIER));
        this.text.setWrap(true);
        this.text.setAlignment(Align.topLeft);
        this.text.setWidth(WIDTH);
        this.text.setTouchable(Touchable.disabled);
        this.addActor(this.text);
    }

    public void setText(String value) {
        this.text.setText(value);
        this.text.setWidth(WIDTH);
        float height = this.text.getPrefHeight();
        this.text.setHeight(height);
        this.text.setPosition(0f, 0f);
        this.setHeight(height);
        this.invalidateHierarchy();
    }
}
