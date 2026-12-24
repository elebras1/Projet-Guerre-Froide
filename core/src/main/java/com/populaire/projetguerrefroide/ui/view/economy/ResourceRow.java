package com.populaire.projetguerrefroide.ui.view.economy;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.widget.TooltipListener;
import com.populaire.projetguerrefroide.protocol.response.NationalMarket;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

import java.util.function.IntConsumer;

public class ResourceRow extends UiWindow {
    private final ResourceTitleEntry title;
    private final ResourceEntry entry;
    private final Label name;
    private final UiCatalog uiCatalog;

    ResourceRow(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, EconomyDrawables drawables, TooltipListener listener, IntConsumer onSelect) {
        super(ui, 231f, 62f);
        this.title = ui.add(this, new ResourceTitleEntry(ui), 0f, 14f, UiAnchor.UPPER_LEFT);
        this.entry = ui.add(this, new ResourceEntry(ui, uiCatalog, textFormat, drawables, listener, onSelect), 0f, 14f, UiAnchor.UPPER_LEFT);
        this.uiCatalog = uiCatalog;
        this.name = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 48f, 0f, 190f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
    }

    void bindTitle(String text) {
        this.title.setTitle(text);
        this.title.setVisible(true);
        this.entry.setVisible(false);
        this.name.setVisible(false);
    }

    void bindGood(NationalMarket market, int position) {
        this.entry.bind(market, position);
        this.name.setText(this.uiCatalog.goodName(market.goodIndex(position)));
        this.name.setVisible(true);
        this.entry.setVisible(true);
        this.title.setVisible(false);
    }
}
