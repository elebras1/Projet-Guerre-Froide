package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class GoodAmounts extends UiWindow {
    private static final int SLOTS = 4;
    private final Image[] goods = new Image[SLOTS];
    private final Label[] amounts = new Label[SLOTS];
    private final ProductionDrawables drawables;
    private final ProductionText text;

    public GoodAmounts(UiBuilder ui, ProductionDrawables drawables, ProductionText text, float spacing) {
        super(ui, spacing * SLOTS, 20f);
        this.drawables = drawables;
        this.text = text;
        for (int slot = 0; slot < SLOTS; slot++) {
            this.goods[slot] = new Image();
            this.goods[slot].setSize(23f, 18f);
            ui.add(this, this.goods[slot], spacing * slot, 1f, UiAnchor.UPPER_LEFT);
            this.amounts[slot] = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, spacing * slot + 24f, 5f, spacing - 24f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT);
        }
    }

    void bind(ProductionOverview production, int type) {
        for (int slot = 0; slot < SLOTS; slot++) {
            boolean used = slot < production.goodCount(type);
            this.goods[slot].setVisible(used);
            this.amounts[slot].setVisible(used);
            if (used) {
                this.goods[slot].setDrawable(this.drawables.good(production.good(type, slot)));
                this.amounts[slot].setText(this.text.compact(production.goodAmount(type, slot)));
            }
        }
    }
}
