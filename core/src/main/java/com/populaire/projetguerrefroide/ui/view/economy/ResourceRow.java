package com.populaire.projetguerrefroide.ui.view.economy;

import com.populaire.projetguerrefroide.protocol.response.NationalMarket;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

import java.util.function.IntConsumer;

public class ResourceRow extends UiWindow {
    private final ResourceTitleEntry title;
    private final ResourceEntry entry;

    ResourceRow(UiBuilder ui, TextFormat textFormat, EconomyDrawables drawables, IntConsumer onSelect) {
        super(ui, 231f, 48f);
        this.title = ui.add(this, new ResourceTitleEntry(ui), 0f, 0f, UiAnchor.UPPER_LEFT);
        this.entry = ui.add(this, new ResourceEntry(ui, textFormat, drawables, onSelect), 0f, 0f, UiAnchor.UPPER_LEFT);
    }

    void bindTitle(String text) {
        this.title.setTitle(text);
        this.title.setVisible(true);
        this.entry.setVisible(false);
    }

    void bindGood(NationalMarket market, int position) {
        this.entry.bind(market, position);
        this.entry.setVisible(true);
        this.title.setVisible(false);
    }
}
