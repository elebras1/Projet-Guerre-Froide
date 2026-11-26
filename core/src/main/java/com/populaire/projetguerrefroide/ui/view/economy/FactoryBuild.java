package com.populaire.projetguerrefroide.ui.view.economy;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.protocol.response.BuildableBuildings;
import com.populaire.projetguerrefroide.protocol.response.Columns;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiEconomySkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class FactoryBuild extends UiWindow {
    private static final int SORT_NAME = 0;
    private static final int SORT_INPUT = 1;
    private static final int SORT_OUTPUT = 2;
    private static final int SORT_WORKFORCE = 3;
    private static final int SORT_COST = 4;
    private static final int SORT_TIME = 5;
    private final Image factoryBuildBg;
    private final Label newFactoryBuildingTitle;
    private final Button nameButton;
    private final Button inputButton;
    private final Button outputButton;
    private final Button workforceButton;
    private final Button costButton;
    private final Button timeButton;
    private final UiList<NewFactoryEntry> newFactoryListbox;
    private final Button cancel;
    private final Label cancelLabel;
    private final UiCatalog uiCatalog;
    private int[] order = new int[32];
    private BuildableBuildings buildings;
    private int sort;
    private boolean descending;
    private int titleRegion = -1;
    private boolean titleAllowed;

    public FactoryBuild(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, EconomyDrawables drawables, EconomyPanelListener listener) {
        super(ui, 746f, 540f);
        this.uiCatalog = uiCatalog;
        Skin economySkin = ui.skin(Skins.UI_ECONOMY);
        this.factoryBuildBg = ui.image(this, economySkin, UiEconomySkin.Drawables.BUILDINGS_BG, 31f, 85f, UiAnchor.UPPER_LEFT);
        this.newFactoryBuildingTitle = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_24, 260f, 87f, 320f, 80f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.nameButton = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_SORT_1_BTN, 70f, 110f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.nameButton, "NAME", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.inputButton = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_SORT_OUTPUT_INPUT_BTN, 138f, 110f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.inputButton, "INPUT", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.outputButton = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_SORT_3_BTN, 302f, 110f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.outputButton, "OUTPUT", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.workforceButton = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_SORT_WORKFORCE_BTN, 470f, 110f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.workforceButton, "WORKFORCE_BUTTON", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.costButton = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_SORT_5_BTN, 552f, 110f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.costButton, "CONSTRUCTION_COST", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.timeButton = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_SORT_TYPE_DATE_BTN, 649f, 110f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.timeButton, "CONSTRUCTION_TIME", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.newFactoryListbox = ui.list(this, 28f, 148f, 749f, 372f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, rowUi -> new NewFactoryEntry(rowUi, uiCatalog, textFormat, drawables, listener));
        this.cancel = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_BACK_BTN, 113f, 523f, UiAnchor.UPPER_LEFT);
        this.cancelLabel = ui.label(this, "CANCEL", FontsSkin.Styles.Label.JOCKEY_16_DARK, 140f, 531f, 90f, 28f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        ui.onClick(this.cancel, listener::onCloseBuildClicked);
        ui.onClick(this.nameButton, () -> this.sortBy(SORT_NAME));
        ui.onClick(this.inputButton, () -> this.sortBy(SORT_INPUT));
        ui.onClick(this.outputButton, () -> this.sortBy(SORT_OUTPUT));
        ui.onClick(this.workforceButton, () -> this.sortBy(SORT_WORKFORCE));
        ui.onClick(this.costButton, () -> this.sortBy(SORT_COST));
        ui.onClick(this.timeButton, () -> this.sortBy(SORT_TIME));
    }

    void bind(BuildableBuildings buildings) {
        this.buildings = buildings;
        if (buildings.regionIndex() != this.titleRegion || buildings.allowed() != this.titleAllowed) {
            this.titleRegion = buildings.regionIndex();
            this.titleAllowed = buildings.allowed();
            this.newFactoryBuildingTitle.setText(buildings.allowed()
                ? this.ui.localise("NEW_BUILDING") + " : " + this.uiCatalog.regionName(buildings.regionIndex())
                : this.ui.localise("NEW_BUILDING_FORBIDDEN"));
        }
        this.refresh();
    }

    private void sortBy(int sort) {
        this.descending = this.sort == sort && !this.descending;
        this.sort = sort;
        if (this.buildings != null) {
            this.refresh();
        }
    }

    private void refresh() {
        int count = this.buildings.count();
        this.order = Columns.fit(this.order, count);
        for (int i = 0; i < count; i++) {
            int building = i;
            int j = i - 1;
            while (j >= 0 && this.before(building, this.order[j])) {
                this.order[j + 1] = this.order[j];
                j--;
            }
            this.order[j + 1] = building;
        }
        this.newFactoryListbox.setRowCount(count);
        for (int position = 0; position < count; position++) {
            this.newFactoryListbox.row(position).bind(this.buildings, this.order[position], position % 2 == 1);
        }
    }

    private boolean before(int first, int second) {
        int comparison = this.compare(first, second);
        return this.descending ? comparison > 0 : comparison < 0;
    }

    private int compare(int first, int second) {
        BuildableBuildings buildings = this.buildings;
        return switch (this.sort) {
            case SORT_INPUT -> Integer.compare(buildings.inputCount(first), buildings.inputCount(second));
            case SORT_OUTPUT -> this.uiCatalog.goodName(buildings.outputGood(first)).compareToIgnoreCase(this.uiCatalog.goodName(buildings.outputGood(second)));
            case SORT_WORKFORCE -> Integer.compare(buildings.workforce(first), buildings.workforce(second));
            case SORT_COST -> Float.compare(buildings.cost(first), buildings.cost(second));
            case SORT_TIME -> Integer.compare(buildings.days(first), buildings.days(second));
            default -> this.uiCatalog.buildingTypeName(buildings.buildingType(first)).compareToIgnoreCase(this.uiCatalog.buildingTypeName(buildings.buildingType(second)));
        };
    }
}
