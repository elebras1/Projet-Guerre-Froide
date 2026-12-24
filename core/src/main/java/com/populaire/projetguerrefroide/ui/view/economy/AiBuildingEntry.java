package com.populaire.projetguerrefroide.ui.view.economy;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.widget.LabelUtils;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class AiBuildingEntry extends UiWindow {
    private static final float TEXT_WIDTH = 210f;
    private final Label buildingName;
    private final Label buildingProv;
    private final UiCatalog uiCatalog;
    private final String mechanization;
    private final String nextIn;
    private final String days;
    private final String waiting;
    private final CharArray text;

    public AiBuildingEntry(UiBuilder ui, UiCatalog uiCatalog) {
        super(ui, 215f, 34f);
        this.uiCatalog = uiCatalog;
        this.mechanization = ui.localise("RGO_MECHANIZATION");
        this.nextIn = ui.localise("ECO_NEXT_IN");
        this.days = ui.localise("ECO_DAYS");
        this.waiting = ui.localise("ECO_WAITING");
        this.text = new CharArray(96);
        this.buildingName = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 0f, 0f, TEXT_WIDTH, 18f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.buildingProv = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 0f, 16f, TEXT_WIDTH, 18f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 2f);
    }

    void bind(int buildingType, int regionIndex, int levels, int daysLeft) {
        this.text.clear();
        this.text.append(buildingType >= 0 ? this.uiCatalog.buildingTypeName(buildingType) : this.mechanization);
        if (levels > 1) {
            this.text.append("  x").append(levels);
        }
        this.buildingName.setText(this.text);
        LabelUtils.truncateLabel(this.buildingName, TEXT_WIDTH);
        this.text.clear();
        this.text.append(this.uiCatalog.regionName(regionIndex)).append(" - ");
        if (daysLeft > 0) {
            this.text.append(this.nextIn).append(' ').append(daysLeft).append(' ').append(this.days);
        } else {
            this.text.append(this.waiting);
        }
        this.buildingProv.setText(this.text);
        LabelUtils.truncateLabel(this.buildingProv, TEXT_WIDTH);
    }
}
