package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

import java.util.function.Supplier;

public class ProductionInfoPart extends UiWindow {
    private final Label prodInfoPopValue;
    private final Label prodInfoManpowerValue;
    private final Label prodInfoLandValue;
    private final Label prodInfoNavalValue;
    private final Label prodInfoAirValue;
    private final ProductionText text;
    private ProductionOverview production;

    public ProductionInfoPart(UiBuilder ui, ProductionText text, ProductionListener listener) {
        super(ui, 100f, 300f);
        this.text = text;
        this.prodInfoPopValue = this.value(ui, 130f, 287f);
        this.prodInfoManpowerValue = this.value(ui, 130f, 315f);
        this.prodInfoLandValue = this.value(ui, 130f, 343f);
        this.prodInfoNavalValue = this.value(ui, 130f, 399f);
        this.prodInfoAirValue = this.value(ui, 130f, 371f);
        this.value(ui, 327f, 315f).setVisible(false);
        this.value(ui, 327f, 343f).setVisible(false);
        this.value(ui, 327f, 371f).setVisible(false);
        this.hover(ui, listener, 281f, () -> text.labelled("POPULATION", text.compact(this.production.population())));
        this.hover(ui, listener, 309f, this::describeManpower);
        this.hover(ui, listener, 337f, () -> this.describeForce(ProductionOverview.LAND, "PRODUCTION_LAND_UNITS"));
        this.hover(ui, listener, 365f, () -> this.describeForce(ProductionOverview.AIR, "PRODUCTION_AIR_UNITS"));
        this.hover(ui, listener, 393f, () -> this.describeForce(ProductionOverview.SEA, "PRODUCTION_SEA_UNITS"));
    }

    void bind(ProductionOverview production) {
        this.production = production;
        this.prodInfoPopValue.setText(this.text.compact(production.population()));
        this.prodInfoManpowerValue.setText(this.text.compact(production.filledPosts()));
        this.prodInfoLandValue.setText(this.text.number(production.forceUnits(ProductionOverview.LAND)));
        this.prodInfoNavalValue.setText(this.text.number(production.forceUnits(ProductionOverview.SEA)));
        this.prodInfoAirValue.setText(this.text.number(production.forceUnits(ProductionOverview.AIR)));
    }

    private Label value(UiBuilder ui, float x, float y) {
        return ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_YELLOW, x, y, 65f, 17f, Align.topRight, UiAnchor.UPPER_LEFT);
    }

    private void hover(UiBuilder ui, ProductionListener listener, float y, Supplier<String> content) {
        ui.hoverArea(this, 20f, y, 186f, 26f, UiAnchor.UPPER_LEFT, () -> listener.showTooltip(content.get()), listener::hideTooltip);
    }

    private String describeManpower() {
        CharArray posts = new CharArray(48);
        posts.append(this.text.compact(this.production.filledPosts())).append(" / ").append(this.text.compact(this.production.posts()));
        return this.text.labelled("PRODUCTION_CREW", posts);
    }

    private String describeForce(int force, String key) {
        return this.text.labelled(key, this.text.number(this.production.forceUnits(force)));
    }
}
