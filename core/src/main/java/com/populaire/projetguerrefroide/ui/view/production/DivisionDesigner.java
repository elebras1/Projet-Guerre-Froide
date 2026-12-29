package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiNewgameSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProductionSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSpycardSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class DivisionDesigner extends UiWindow {
    private final UiList<TemplateSingleItem> templatesQueue;
    private final UiList<TheatreNeedEntry> aiNeedQueue;
    private final UiList<BrigadeEntry> brigadeQueue;
    private final Label deployment;
    private final Label sizeValue;
    private final SelectedUnit selectedUnit;
    private final UnitOrder unitOrder;
    private final ProductionText text;
    private ProductionOverview production;
    private long selectedTypeId;

    public DivisionDesigner(UiBuilder ui, ProductionDrawables drawables, ProductionText text, ProductionListener listener) {
        super(ui, 1120f, 768f);
        this.text = text;
        Skin productionSkin = ui.skin(Skins.UI_PRODUCTION);
        Skin newGameSkin = ui.skin(Skins.UI_NEWGAME);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.PROD_SHADOW, -22f, -5f, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.DIVISION_DESIGN_BG, -22f, -5f, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.LAND_BADGE, 270f, 50f, UiAnchor.UPPER_LEFT);
        ui.label(this, "BUILD_DIVISION", FontsSkin.Styles.Label.JOCKEY_30_GLOW_GREEN, 45f, 30f, 600f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT);
        Button cancel = ui.button(this, ui.skin(Skins.UI), UiSkin.Styles.Button.CLOSE_BTN, 1035f, 29f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, cancel, Input.Keys.ESCAPE);
        ui.onClick(cancel, listener::onCloseBuilderClicked);
        this.deployment = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 58f, 100f, 300f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.deployment.setEllipsis(true);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.ICON_STR, 373f, 97f, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.ICON_ORG, 435f, 97f, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.PROD_SCREEN_ICON_MONEY, 501f, 97f, UiAnchor.UPPER_LEFT);
        ui.image(this, ui.skin(Skins.UI_SPYCARD), UiSpycardSkin.Drawables.SPY_ACTION_DURATION, 574f, 98f, UiAnchor.UPPER_LEFT);
        this.templatesQueue = ui.list(this, 50f, 124f, 574f, 383f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, rowUi -> new TemplateSingleItem(rowUi, drawables, text, listener, this::select));
        ui.button(this, newGameSkin, UiNewgameSkin.Styles.Button.GEN_BTN, 714f, 521f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, newGameSkin, UiNewgameSkin.Styles.Button.GEN_BTN, 714f, 560f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.label(this, "PRODUCTION_GOODS_REQUIRED", FontsSkin.Styles.Label.JOCKEY_24, 678f, 318f, 350f, 22f, Align.top, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.aiNeedQueue = ui.list(this, 672f, 349f, 353f, 162f, UiAnchor.UPPER_LEFT, 2f, 0f, 0f, rowUi -> new TheatreNeedEntry(rowUi, drawables, text));
        ui.label(this, "PRODUCTION_UPKEEP", FontsSkin.Styles.Label.JOCKEY_24, 60f, 516f, 410f, 22f, Align.top, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.brigadeQueue = ui.list(this, 46f, 558f, 584f, 154f, UiAnchor.UPPER_LEFT, 2.5f, 0f, 0f, rowUi -> new BrigadeEntry(rowUi, drawables, text));
        ui.image(this, productionSkin, UiProductionSkin.Drawables.ICON_CW, 479f, 520f, UiAnchor.UPPER_LEFT).setVisible(false);
        this.sizeValue = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_YELLOW, 547f, 522f, 93f, 12f, Align.top, UiAnchor.UPPER_LEFT, 0f, 2f);
        this.selectedUnit = ui.add(this, new SelectedUnit(ui, ProductionOverview.LAND, drawables, text, listener), 0f, 0f, UiAnchor.UPPER_LEFT);
        this.unitOrder = ui.add(this, new UnitOrder(ui, false, text, listener), 0f, 0f, UiAnchor.UPPER_LEFT);
    }

    public void setData(ProductionOverview production) {
        this.production = production;
        this.show();
    }

    private void select(long unitTypeId) {
        this.selectedTypeId = unitTypeId;
        this.unitOrder.reset();
        this.show();
    }

    private void show() {
        this.deployment.setText(this.text.labelledDeployment(this.production, ProductionOverview.LAND));
        int selected = this.production.typeOrCheapest(ProductionOverview.LAND, this.selectedTypeId);
        this.templatesQueue.setRowCount(this.production.typeCount(ProductionOverview.LAND));
        for (int type = 0; type < this.production.typeCount(); type++) {
            if (this.production.force(type) == ProductionOverview.LAND) {
                this.templatesQueue.row(this.production.costRank(type)).bind(this.production, type, type == selected);
            }
        }
        boolean found = selected >= 0;
        this.selectedUnit.setVisible(found);
        this.unitOrder.setVisible(found);
        this.aiNeedQueue.setRowCount(found ? this.production.goodCount(selected) : 0);
        this.brigadeQueue.setRowCount(found ? this.production.upkeepGoodCount(selected) : 0);
        this.sizeValue.setVisible(found);
        if (!found) {
            return;
        }
        this.selectedUnit.bind(this.production, selected);
        this.unitOrder.bind(this.production, selected);
        for (int position = 0; position < this.production.goodCount(selected); position++) {
            this.aiNeedQueue.row(position).bind(this.production, selected, position);
        }
        for (int position = 0; position < this.production.upkeepGoodCount(selected); position++) {
            this.brigadeQueue.row(position).bind(this.production, selected, position);
        }
        this.sizeValue.setText(this.text.fixed(this.production.upkeepCost(selected), 1));
    }
}
