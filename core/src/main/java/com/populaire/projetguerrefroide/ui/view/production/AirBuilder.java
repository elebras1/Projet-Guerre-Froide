package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProductionSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSpycardSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class AirBuilder extends UiWindow {
    private final UiList<BuildAirEntry> queue;
    private final UiList<TheatreNeedEntry> aiNeedQueue;
    private final Label deployment;
    private final SelectedUnit selectedUnit;
    private final UnitOrder unitOrder;
    private final ProductionText text;
    private ProductionOverview production;
    private long selectedTypeId;

    public AirBuilder(UiBuilder ui, ProductionDrawables drawables, ProductionText text, ProductionListener listener) {
        super(ui, 1120f, 768f);
        this.text = text;
        Skin productionSkin = ui.skin(Skins.UI_PRODUCTION);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.PROD_SHADOW, -22f, -5f, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.AIR_DIVISION_BG, -22f, -5f, UiAnchor.UPPER_LEFT);
        ui.label(this, "BUILD_AIR", FontsSkin.Styles.Label.JOCKEY_30_GLOW_GREEN, 45f, 30f, 600f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.AIR_BADGE, 272f, 46f, UiAnchor.UPPER_LEFT);
        Button cancel = ui.button(this, ui.skin(Skins.UI), UiSkin.Styles.Button.CLOSE_BTN, 1035f, 29f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, cancel, Input.Keys.ESCAPE);
        ui.onClick(cancel, listener::onCloseBuilderClicked);
        this.deployment = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 58f, 100f, 300f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.deployment.setEllipsis(true);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.ICON_STR, 373f, 97f, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.ICON_ORG, 435f, 97f, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.PROD_SCREEN_ICON_MONEY, 501f, 97f, UiAnchor.UPPER_LEFT);
        ui.image(this, ui.skin(Skins.UI_SPYCARD), UiSpycardSkin.Drawables.SPY_ACTION_DURATION, 574f, 98f, UiAnchor.UPPER_LEFT);
        this.queue = ui.list(this, 53f, 125f, 571f, 533f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, rowUi -> new BuildAirEntry(rowUi, drawables, text, listener, this::select));
        ui.label(this, "PRODUCTION_GOODS_REQUIRED", FontsSkin.Styles.Label.JOCKEY_24, 678f, 318f, 350f, 22f, Align.top, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.aiNeedQueue = ui.list(this, 672f, 349f, 353f, 159f, UiAnchor.UPPER_LEFT, 2f, 0f, 0f, rowUi -> new TheatreNeedEntry(rowUi, drawables, text));
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.AIR_NUKE_SWITCH_TGL, 693f, 519f, UiAnchor.UPPER_LEFT).setVisible(false);
        this.selectedUnit = ui.add(this, new SelectedUnit(ui, ProductionOverview.AIR, drawables, text, listener), 0f, 0f, UiAnchor.UPPER_LEFT);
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
        this.deployment.setText(this.text.labelledDeployment(this.production, ProductionOverview.AIR));
        int selected = this.production.typeOrCheapest(ProductionOverview.AIR, this.selectedTypeId);
        this.queue.setRowCount(this.production.typeCount(ProductionOverview.AIR));
        for (int type = 0; type < this.production.typeCount(); type++) {
            if (this.production.force(type) == ProductionOverview.AIR) {
                this.queue.row(this.production.costRank(type)).bind(this.production, type, type == selected);
            }
        }
        boolean found = selected >= 0;
        this.selectedUnit.setVisible(found);
        this.unitOrder.setVisible(found);
        this.aiNeedQueue.setRowCount(found ? this.production.goodCount(selected) : 0);
        if (!found) {
            return;
        }
        this.selectedUnit.bind(this.production, selected);
        this.unitOrder.bind(this.production, selected);
        for (int position = 0; position < this.production.goodCount(selected); position++) {
            this.aiNeedQueue.row(position).bind(this.production, selected, position);
        }
    }
}
