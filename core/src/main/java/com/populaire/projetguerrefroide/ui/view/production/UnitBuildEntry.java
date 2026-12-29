package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiEconomySkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class UnitBuildEntry extends UiWindow {
    private final Label unitName;
    private final Label attack;
    private final Label defence;
    private final Label organisation;
    private final Label speed;
    private final Label cost;
    private final Label days;
    private final UiCatalog uiCatalog;
    private final TextFormat textFormat;
    private final CharArray text = new CharArray(32);
    private ProductionOverview production;
    private int type;
    private long unitTypeId;
    private boolean deployable;

    public UnitBuildEntry(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, ProductionListener listener) {
        super(ui, 731f, 34f);
        this.uiCatalog = uiCatalog;
        this.textFormat = textFormat;
        Skin economySkin = ui.skin(Skins.UI_ECONOMY);
        this.cell(ui, economySkin, 44f, 228f);
        this.unitName = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 54f, 9f, 210f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.attack = this.column(ui, economySkin, 275f, 54f);
        this.defence = this.column(ui, economySkin, 331f, 54f);
        this.organisation = this.column(ui, economySkin, 387f, 54f);
        this.speed = this.column(ui, economySkin, 444f, 78f);
        this.cost = this.column(ui, economySkin, 525f, 94f);
        this.days = this.column(ui, economySkin, 622f, 100f);
        ui.tooltip(this, listener, this::describe);
        ui.onClick(this, () -> {
            if (this.deployable) {
                listener.onUnitTypeClicked(this.unitTypeId);
            }
        });
    }

    void bind(ProductionOverview production, int type) {
        this.production = production;
        this.type = type;
        this.unitTypeId = production.unitTypeId(type);
        this.deployable = production.deployable(type);
        this.unitName.setText(this.ui.localise(production.unitName(type)));
        this.number(this.attack, Math.round(production.attack(type)));
        this.number(this.defence, Math.round(production.defence(type)));
        this.number(this.organisation, production.organisation(type));
        this.number(this.speed, Math.round(production.speed(type)));
        this.text.clear();
        this.cost.setText(this.textFormat.compact(this.text, Math.round(production.cost(type))));
        this.number(this.days, production.days(type));
        this.setColor(1f, 1f, 1f, this.deployable ? 1f : 0.5f);
    }

    private Label column(UiBuilder ui, Skin skin, float x, float width) {
        this.cell(ui, skin, x, width);
        return ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, x, 9f, width, 16f, Align.top, UiAnchor.UPPER_LEFT);
    }

    private void cell(UiBuilder ui, Skin skin, float x, float width) {
        ui.regionImage(this, skin, UiEconomySkin.Drawables.FACTORY_BAR, 179, 18, 163, 30, x, 2f, UiAnchor.UPPER_LEFT).setSize(width, 30f);
    }

    private void number(Label label, int value) {
        this.text.clear();
        label.setText(this.text.append(value));
    }

    private String describe() {
        CharArray out = new CharArray(192);
        out.append(this.ui.localise(this.production.unitName(this.type)));
        for (int position = 0; position < this.production.goodCount(this.type); position++) {
            out.append('\n').append(this.uiCatalog.goodName(this.production.good(this.type, position))).append(" : ");
            this.textFormat.appendFixed(out, this.production.goodAmount(this.type, position), 0);
        }
        if (!this.deployable) {
            out.append('\n').append(this.ui.localise("PRODUCTION_NO_BASE"));
        }
        return out.toString();
    }
}
