package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiPoliticsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProductionSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSpycardSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class ShipBuilder extends UiWindow {
    private final UiList<BuildShipEntry> queue;
    private final UiList<NavalTheatreSelectEntry> aiNeedQueue;
    private final UiList<WeaponStatEntry> modelstatList;
    private final Label deployment;
    private final Label shipname;
    private final Image hull;
    private final SelectedUnit selectedUnit;
    private final UnitOrder unitOrder;
    private final ProductionDrawables drawables;
    private final ProductionText text;
    private ProductionOverview production;
    private long selectedTypeId;

    public ShipBuilder(UiBuilder ui, ProductionDrawables drawables, ProductionText text, ProductionListener listener) {
        super(ui, 1120f, 768f);
        this.drawables = drawables;
        this.text = text;
        Skin productionSkin = ui.skin(Skins.UI_PRODUCTION);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.NAVAL_BG_SHADOW, -22f, -5f, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.NAVAL_BG, -22f, -5f, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.NAVAL_EMBLEM, 270f, 41f, UiAnchor.UPPER_LEFT);
        ui.label(this, "BUILD_SHIP", FontsSkin.Styles.Label.JOCKEY_30_GLOW_GREEN, 45f, 30f, 600f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT);
        Button cancel = ui.button(this, ui.skin(Skins.UI), UiSkin.Styles.Button.CLOSE_BTN, 1035f, 29f, UiAnchor.UPPER_LEFT);
        ui.shortcut(this, cancel, Input.Keys.ESCAPE);
        ui.onClick(cancel, listener::onCloseBuilderClicked);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.NAVAL_ICON_NAME_BTN, 70f, 108f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.NAVAL_ICON_CARRIER_BTN, 142f, 100f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.NAVAL_ICON_CAPITAL_BTN, 202f, 100f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.NAVAL_ICON_SUB_BTN, 264f, 100f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.NAVAL_ICON_TRANSPORT_BTN, 326f, 100f, UiAnchor.UPPER_LEFT).setVisible(false);
        this.deployment = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 58f, 100f, 300f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.deployment.setEllipsis(true);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.ICON_STR, 397f, 97f, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.PROD_SCREEN_ICON_MONEY, 477f, 97f, UiAnchor.UPPER_LEFT);
        ui.image(this, ui.skin(Skins.UI_SPYCARD), UiSpycardSkin.Drawables.SPY_ACTION_DURATION, 540f, 98f, UiAnchor.UPPER_LEFT);
        this.queue = ui.list(this, 50f, 124f, 574f, 383f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, rowUi -> new BuildShipEntry(rowUi, drawables, text, listener, this::select));
        this.hull = ui.image(this, productionSkin, UiProductionSkin.Drawables.NONE_HULL, 35f, 535f, UiAnchor.UPPER_LEFT);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.NAVAL_ICON_WEAPONS, 57f, 542f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.NAVAL_ICON_LENGTH, 57f, 557f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.label(this, "PRODUCTION_GOODS_REQUIRED", FontsSkin.Styles.Label.JOCKEY_24, 672f, 318f, 240f, 22f, Align.top, UiAnchor.UPPER_LEFT, 0f, 2f).setEllipsis(true);
        this.aiNeedQueue = ui.list(this, 673f, 351f, 215f, 136f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, rowUi -> new NavalTheatreSelectEntry(rowUi, drawables, text));
        this.modelstatList = ui.list(this, 954f, 562f, 90f, 142f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, rowUi -> new WeaponStatEntry(rowUi, drawables, text, listener));
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.NAVAL_BTN_RESET_BTN, 731f, 537f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.NAVAL_BTN_DEFAULT_BTN, 731f, 561f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.NAVAL_BTN_SAVE_BTN, 731f, 609f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.NAVAL_BTN_LOAD_BTN, 731f, 633f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.NAVAL_BTN_CAG_TGL, 731f, 689f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, ui.skin(Skins.UI_POLITICS), UiPoliticsSkin.Styles.Button.POLITICS_INFO_BTN, 1025f, 70f, UiAnchor.UPPER_LEFT).setVisible(false);
        this.shipname = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_YELLOW, 768f, 528f, 290f, 18f, Align.top, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.selectedUnit = ui.add(this, new SelectedUnit(ui, ProductionOverview.SEA, drawables, text, listener), 0f, 0f, UiAnchor.UPPER_LEFT);
        this.unitOrder = ui.add(this, new UnitOrder(ui, true, text, listener), 0f, 0f, UiAnchor.UPPER_LEFT);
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
        this.deployment.setText(this.text.labelledDeployment(this.production, ProductionOverview.SEA));
        int selected = this.production.typeOrCheapest(ProductionOverview.SEA, this.selectedTypeId);
        this.queue.setRowCount(this.production.typeCount(ProductionOverview.SEA));
        for (int type = 0; type < this.production.typeCount(); type++) {
            if (this.production.force(type) == ProductionOverview.SEA) {
                this.queue.row(this.production.costRank(type)).bind(this.production, type, type == selected);
            }
        }
        boolean found = selected >= 0;
        this.selectedUnit.setVisible(found);
        this.unitOrder.setVisible(found);
        this.hull.setVisible(found);
        this.shipname.setVisible(found);
        this.aiNeedQueue.setRowCount(found ? this.production.goodCount(selected) : 0);
        this.modelstatList.setRowCount(found ? this.production.upkeepGoodCount(selected) : 0);
        if (!found) {
            return;
        }
        this.selectedUnit.bind(this.production, selected);
        this.unitOrder.bind(this.production, selected);
        this.hull.setDrawable(this.drawables.hull(this.production.unitName(selected)));
        this.shipname.setText(this.ui.localise(this.production.unitName(selected)));
        for (int position = 0; position < this.production.goodCount(selected); position++) {
            this.aiNeedQueue.row(position).bind(this.production, selected, position);
        }
        for (int position = 0; position < this.production.upkeepGoodCount(selected); position++) {
            this.modelstatList.row(position).bind(this.production, selected, position);
        }
    }
}
