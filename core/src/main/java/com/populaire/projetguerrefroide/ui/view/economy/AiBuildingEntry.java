package com.populaire.projetguerrefroide.ui.view.economy;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.widget.LabelUtils;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class AiBuildingEntry extends UiWindow {
    private static final float NAME_WIDTH = 120f;
    private static final float REGION_WIDTH = 95f;
    private final Label buildingName;
    private final Label buildingProv;
    private final UiCatalog uiCatalog;
    private final String mechanization;
    private int buildingType;
    private int regionIndex;

    public AiBuildingEntry(UiBuilder ui, UiCatalog uiCatalog) {
        super(ui, 150f, 22f);
        this.uiCatalog = uiCatalog;
        this.mechanization = ui.localise("RGO_MECHANIZATION");
        this.buildingType = -2;
        this.regionIndex = -2;
        this.buildingName = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 0f, 0f, 140f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.buildingProv = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 80f, 2f, 140f, 32f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 2f);
    }

    void bind(int buildingType, int regionIndex) {
        if (buildingType != this.buildingType) {
            this.buildingType = buildingType;
            String name = buildingType >= 0 ? this.uiCatalog.buildingTypeName(buildingType) : this.mechanization;
            this.buildingName.setText(name);
            LabelUtils.truncateLabel(this.buildingName, NAME_WIDTH);
        }
        if (regionIndex != this.regionIndex) {
            this.regionIndex = regionIndex;
            this.buildingProv.setText(this.uiCatalog.regionName(regionIndex));
            LabelUtils.truncateLabel(this.buildingProv, REGION_WIDTH);
        }
    }
}
