package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProductionSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class ConvoyEntry extends UiWindow {
    static final String[] FORCE_KEYS = {"BUILD_DIVISION", "BUILD_SHIP", "BUILD_AIR"};
    private final Label convoyName;
    private final Label supplyNumber;
    private final Label fuelNumber;
    private final Label numConvoys;
    private final ProductionText text;
    private ProductionOverview production;
    private int force = -1;

    public ConvoyEntry(UiBuilder ui, ProductionText text, ProductionListener listener) {
        super(ui, 351f, 27f);
        this.text = text;
        ui.image(this, ui.skin(Skins.UI_PRODUCTION), UiProductionSkin.Drawables.LOGISTICS_PLATE_GREEN_BTN, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.convoyName = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, -1f, 7f, 150f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.supplyNumber = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 90f, 7f, 130f, 16f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.fuelNumber = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 163f, 7f, 130f, 16f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.numConvoys = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 249f, 7f, 130f, 16f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
        ui.tooltip(this, listener, this::describe);
    }

    void bind(ProductionOverview production, int force) {
        this.production = production;
        if (this.force != force) {
            this.force = force;
            this.convoyName.setText(this.ui.localise(FORCE_KEYS[force]));
        }
        this.supplyNumber.setText(this.text.fixed(production.forceAmmunition(force), 1));
        this.fuelNumber.setText(this.text.fixed(production.forceFuel(force), 1));
        this.numConvoys.setText(this.text.number(production.forceUnits(force)));
    }

    private String describe() {
        CharArray out = new CharArray(192);
        out.append(this.ui.localise(FORCE_KEYS[this.force]));
        out.append('\n').append(this.text.labelled("PRODUCTION_DAILY_AMMUNITION", this.text.fixed(this.production.forceAmmunition(this.force), 1)));
        out.append('\n').append(this.text.labelled("PRODUCTION_DAILY_FUEL", this.text.fixed(this.production.forceFuel(this.force), 1)));
        out.append('\n').append(this.text.labelled("PRODUCTION_IN_SERVICE", this.text.number(this.production.forceUnits(this.force))));
        return out.toString();
    }
}
