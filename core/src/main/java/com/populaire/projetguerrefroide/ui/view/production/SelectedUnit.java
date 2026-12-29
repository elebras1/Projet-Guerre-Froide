package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProductionSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class SelectedUnit extends UiWindow {
    private static final int STATISTICS = 6;
    private static final float[][] STATISTIC_POSITIONS = {
        {685f, 718f, 801f, 914f, 974f, 1011f},
        {687f, 727f, 767f, 807f, 847f, 887f},
        {680f, 800f, 825f, 971f, 995f, 1018f}
    };
    private static final String[][] STATISTIC_ICONS = {
        {UiProductionSkin.Drawables.ICON_ORG, UiProductionSkin.Drawables.ICON_SA, UiProductionSkin.Drawables.ICON_DEF, UiProductionSkin.Drawables.ICON_SPEED, UiProductionSkin.Drawables.ICON_SC, UiProductionSkin.Drawables.ICON_OC},
        {UiProductionSkin.Drawables.ICON_ORG, UiProductionSkin.Drawables.ICON_SEA_A, UiProductionSkin.Drawables.ICON_DEF, UiProductionSkin.Drawables.ICON_SPEED, UiProductionSkin.Drawables.ICON_SC, UiProductionSkin.Drawables.ICON_OC},
        {UiProductionSkin.Drawables.ICON_ORG, UiProductionSkin.Drawables.ICON_AIR_A, UiProductionSkin.Drawables.ICON_AD, UiProductionSkin.Drawables.ICON_SPEED, UiProductionSkin.Drawables.ICON_SC, UiProductionSkin.Drawables.ICON_OC}
    };
    private static final String[] STAMPS = {UiProductionSkin.Drawables.LAND_STAMP_CLIP, UiProductionSkin.Drawables.NAVAL_STAMP_CLIP, UiProductionSkin.Drawables.AIR_STAMP};
    private final Image selectedPhoto;
    private final Label selectUnitText;
    private final Label icCostValue;
    private final Label unitMoneyCost;
    private final Label buildTimeValue;
    private final Label mpCostValue;
    private final Label[] statistics = new Label[STATISTICS];
    private final ProductionDrawables drawables;
    private final ProductionText text;
    private ProductionOverview production;
    private int type;

    public SelectedUnit(UiBuilder ui, int force, ProductionDrawables drawables, ProductionText text, ProductionListener listener) {
        super(ui, 1120f, 320f);
        this.drawables = drawables;
        this.text = text;
        Skin productionSkin = ui.skin(Skins.UI_PRODUCTION);
        this.selectedPhoto = ui.image(this, productionSkin, UiProductionSkin.Drawables.MODEL_IMAGE_EMPTY, 685f, 86f, UiAnchor.UPPER_LEFT);
        this.selectUnitText = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 685f, 212f, 288f, 14f, Align.top, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, STAMPS[force], 671f, 72f, UiAnchor.UPPER_LEFT);
        this.icCostValue = this.value(ui, listener, UiProductionSkin.Drawables.PROD_SCREEN_ICON_DAILY_MONEY, 979f, 86f, "PRODUCTION_DAILY_COST");
        this.unitMoneyCost = this.value(ui, listener, UiProductionSkin.Drawables.PROD_SCREEN_ICON_MONEY, 976f, 123f, "CONSTRUCTION_COST");
        this.buildTimeValue = this.value(ui, listener, UiProductionSkin.Drawables.PROD_SCREEN_ICON_TIME, 978f, 161f, "CONSTRUCTION_TIME");
        this.mpCostValue = this.value(ui, listener, UiProductionSkin.Drawables.PROD_SCREEN_ICON_STRENGTH, 977f, 199f, "PRODUCTION_CREW");
        for (int statistic = 0; statistic < STATISTICS; statistic++) {
            float x = STATISTIC_POSITIONS[force][statistic];
            ui.image(this, productionSkin, STATISTIC_ICONS[force][statistic], x, 254f, UiAnchor.UPPER_LEFT);
            this.statistics[statistic] = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, x - 17f, 280f, 50f, 10f, Align.top, UiAnchor.UPPER_LEFT, 0f, 2f);
        }
        ui.hoverArea(this, 680f, 250f, 360f, 48f, UiAnchor.UPPER_LEFT, () -> listener.showTooltip(text.unitType(this.production, this.type)), listener::hideTooltip);
    }

    void bind(ProductionOverview production, int type) {
        this.production = production;
        this.type = type;
        String unitType = production.unitName(type);
        this.selectedPhoto.setDrawable(this.drawables.photo(unitType));
        this.selectUnitText.setText(this.ui.localise(unitType));
        this.icCostValue.setText(this.text.compact(production.cost(type) / production.days(type)));
        this.unitMoneyCost.setText(this.text.compact(production.cost(type)));
        this.buildTimeValue.setText(this.text.number(production.days(type)));
        this.mpCostValue.setText(this.text.number(production.crew(type)));
        this.statistics[0].setText(this.text.number(production.organisation(type)));
        this.statistics[1].setText(this.text.fixed(production.attack(type), 0));
        this.statistics[2].setText(this.text.fixed(production.defence(type), 0));
        this.statistics[3].setText(this.text.fixed(production.speed(type), 0));
        this.statistics[4].setText(this.text.fixed(production.upkeepCost(type), 1));
        this.statistics[5].setText(this.text.fixed(production.fuel(type), 2));
    }

    private Label value(UiBuilder ui, ProductionListener listener, String icon, float x, float y, String key) {
        ui.image(this, ui.skin(Skins.UI_PRODUCTION), icon, x, y, UiAnchor.UPPER_LEFT);
        Label value = ui.label(this, "", FontsSkin.Styles.Label.DANGER_14, 973f, y + 18f, 60f, 10f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 2f);
        ui.hoverArea(this, 978f, y, 62f, 36f, UiAnchor.UPPER_LEFT, () -> listener.showTooltip(this.ui.localise(key)), listener::hideTooltip);
        return value;
    }
}
