package com.populaire.projetguerrefroide.ui.view.diplomacy;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class DiploStatusEntry extends UiWindow {
    private final Label text;

    public DiploStatusEntry(UiBuilder ui) {
        super(ui, 128f, 16f);
        this.text = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 0f, 0f, 136f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.text.setEllipsis(true);
    }

    public void setText(CharSequence text) {
        this.text.setText(text);
    }
}
