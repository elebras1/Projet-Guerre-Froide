package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.github.tommyettinger.ds.IntList;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiEconomySkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class UnitBuild extends UiWindow {
    private final Label title;
    private final UiList<UnitBuildEntry> unitListbox;
    private final IntList sorted = new IntList();
    private int titleForce = -1;

    public UnitBuild(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, ProductionListener listener) {
        super(ui, 746f, 540f);
        Skin economySkin = ui.skin(Skins.UI_ECONOMY);
        ui.image(this, economySkin, UiEconomySkin.Drawables.BUILDINGS_BG, 31f, 85f, UiAnchor.UPPER_LEFT);
        this.title = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_24, 260f, 87f, 320f, 30f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.header(ui, economySkin, UiEconomySkin.Styles.Button.ECO_SORT_OUTPUT_INPUT_BTN, "NAME", 70f, 231f);
        this.header(ui, economySkin, UiEconomySkin.Styles.Button.ECO_SORT_1_BTN, "PRODUCTION_ATTACK", 302f, 56f);
        this.header(ui, economySkin, UiEconomySkin.Styles.Button.ECO_SORT_1_BTN, "PRODUCTION_DEFENCE", 358f, 56f);
        this.header(ui, economySkin, UiEconomySkin.Styles.Button.ECO_SORT_1_BTN, "PRODUCTION_ORGANISATION", 414f, 56f);
        this.header(ui, economySkin, UiEconomySkin.Styles.Button.ECO_SORT_WORKFORCE_BTN, "PRODUCTION_SPEED", 470f, 80f);
        this.header(ui, economySkin, UiEconomySkin.Styles.Button.ECO_SORT_5_BTN, "CONSTRUCTION_COST", 552f, 95f);
        this.header(ui, economySkin, UiEconomySkin.Styles.Button.ECO_SORT_TYPE_DATE_BTN, "CONSTRUCTION_TIME", 649f, 146f);
        this.unitListbox = ui.list(this, 28f, 148f, 749f, 372f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, rowUi -> new UnitBuildEntry(rowUi, uiCatalog, textFormat, listener));
        Button cancel = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_BACK_BTN, 113f, 523f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(cancel, "CANCEL", FontsSkin.Styles.Label.JOCKEY_16_DARK);
        ui.onClick(cancel, listener::onCloseUnitBuildClicked);
    }

    public void setData(ProductionOverview production, int force) {
        if (force != this.titleForce) {
            this.titleForce = force;
            this.title.setText(this.ui.localise(switch (force) {
                case ProductionOverview.SEA -> "BUILD_SHIP";
                case ProductionOverview.AIR -> "BUILD_AIR";
                default -> "BUILD_DIVISION";
            }));
        }
        this.sorted.clear();
        for (int type = 0; type < production.typeCount(); type++) {
            if (production.force(type) != force) {
                continue;
            }
            int position = this.sorted.size();
            while (position > 0 && production.cost(this.sorted.get(position - 1)) > production.cost(type)) {
                position--;
            }
            this.sorted.insert(position, type);
        }
        this.unitListbox.setRowCount(this.sorted.size());
        for (int row = 0; row < this.sorted.size(); row++) {
            this.unitListbox.row(row).bind(production, this.sorted.get(row));
        }
    }

    private void header(UiBuilder ui, Skin skin, String style, String key, float x, float width) {
        Button plate = ui.button(this, skin, style, x, 110f, UiAnchor.UPPER_LEFT);
        plate.setWidth(width);
        plate.setTouchable(Touchable.disabled);
        ui.buttonLabel(plate, key, FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
    }
}
