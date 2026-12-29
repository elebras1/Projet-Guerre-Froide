package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProductionSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class DeploymentItem extends UiWindow {
    private final Image unitCounter;
    private final Image deploymentEquipmentBar;
    private final Label unitName;
    private final Label unitCount;
    private final ProductionDrawables drawables;
    private final ProductionText text;
    private ProductionOverview production;
    private int service;

    public DeploymentItem(UiBuilder ui, ProductionDrawables drawables, ProductionText text, ProductionListener listener) {
        super(ui, 355f, 28f);
        this.drawables = drawables;
        this.text = text;
        Skin productionSkin = ui.skin(Skins.UI_PRODUCTION);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.PROD_DEPLOYMENT_LAND1_BTN, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.unitCounter = ui.image(this, ui.skin(Skins.UI_WAR), UiWarSkin.Drawables.COUNTER_SMALL_TANK, 2f, 1f, UiAnchor.UPPER_LEFT);
        this.deploymentEquipmentBar = ui.image(this, productionSkin, UiProductionSkin.Drawables.DEPLOYMENT_EQUIP_BAR, 50f, 5f, UiAnchor.UPPER_LEFT);
        this.unitName = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 68f, 11f, 220f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.unitName.setEllipsis(true);
        this.unitCount = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 290f, 11f, 55f, 16f, Align.topRight, UiAnchor.UPPER_LEFT);
        ui.tooltip(this, listener, this::describe);
    }

    void bind(ProductionOverview production, int service) {
        this.production = production;
        this.service = service;
        String name = production.serviceName(service);
        this.unitCounter.setDrawable(this.drawables.smallCounter(name));
        this.unitName.setText(this.ui.localise(name));
        this.unitCount.setText(this.text.number(production.serviceUnits(service)));
        this.deploymentEquipmentBar.setScaleY(Math.clamp(production.serviceStrength(service), 0f, 1f));
    }

    private String describe() {
        CharArray out = new CharArray(128);
        out.append(this.ui.localise(this.production.serviceName(this.service)));
        out.append('\n').append(this.text.labelled("PRODUCTION_IN_SERVICE", this.text.number(this.production.serviceUnits(this.service))));
        out.append('\n').append(this.text.labelled("WAR_STRENGTH", this.text.percent(this.production.serviceStrength(this.service))));
        return out.toString();
    }
}
