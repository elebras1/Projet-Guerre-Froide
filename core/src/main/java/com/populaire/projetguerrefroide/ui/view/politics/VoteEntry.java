package com.populaire.projetguerrefroide.ui.view.politics;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class VoteEntry extends UiWindow {
    private final Image color;
    private final Label name;
    private final Label share;

    public VoteEntry(UiBuilder ui) {
        super(ui, 150f, 15f);
        this.color = ui.add(this, new Image(ui.context().getColorTexturePool().whiteRegion()), 0f, 4f, UiAnchor.UPPER_LEFT);
        this.color.setSize(8f, 8f);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 12f, 0f, 100f, 15f, Align.left, UiAnchor.UPPER_LEFT);
        this.name.setEllipsis(true);
        this.share = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 112f, 0f, 38f, 15f, Align.right, UiAnchor.UPPER_LEFT);
    }

    public void setVote(int ideologyColor, CharSequence name, CharSequence share) {
        this.color.getColor().set(ideologyColor);
        this.name.setText(name);
        this.share.setText(share);
    }
}
