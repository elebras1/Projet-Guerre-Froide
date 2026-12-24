package com.populaire.projetguerrefroide.ui.view.economy;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.populaire.projetguerrefroide.protocol.response.Columns;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.widget.TooltipListener;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.response.NationalMarket;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiEconomySkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class EconomyResourceView extends UiWindow {
    private static final String[] GROUP_TITLES = {"GOODS_RESOURCES", "GOODS_ADVANCED", "GOODS_SERVICES", "GOODS_MILITARY"};
    private static final String[] DETAIL_KEYS = {"MARKET_PRODUCTION", "MARKET_IMPORTS", "MARKET_EXPORTS", "MARKET_DEMAND", "MARKET_STOCK", "MARKET_BASE_PRICE"};
    private static final int SORT_NONE = 0;
    private static final int SORT_PRODUCTION = 1;
    private static final int SORT_DEMAND = 2;
    private static final int SORT_PRICE = 3;
    private static final float DETAIL_Y = 75f;
    private static final float DETAIL_PITCH = 24f;
    private final Image bgTrade;
    private final Label decisionsLabel;
    private final UiList<ResourceRow> resourcesListbox;
    private final Label[] detailLabels;
    private final Label[] detailValues;
    private final TextFormat textFormat;
    private final CharArray text;
    private final Runnable onSelectionChanged;
    private NationalMarket market;
    private int selectedGood;
    private int[] order = new int[64];
    private int sort;

    public EconomyResourceView(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, EconomyDrawables drawables, TooltipListener listener, Runnable onSelectionChanged) {
        super(ui, 300f, 400f);
        this.textFormat = textFormat;
        this.text = new CharArray(32);
        this.onSelectionChanged = onSelectionChanged;
        this.selectedGood = -1;
        Skin economySkin = ui.skin(Skins.UI_ECONOMY);
        this.bgTrade = ui.image(this, economySkin, UiEconomySkin.Drawables.ECO_TRADE_BG, 15f, 43f, UiAnchor.UPPER_LEFT);
        this.decisionsLabel = ui.label(this, "TRADE_MARKET", FontsSkin.Styles.Label.JOCKEY_24, -15f, 254f, 320f, 32f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
        // resources_linechart : GFX_resources_linechart (sprite absent des .gfx EvW)
        // groups_button : GFX_eco_groups_button (sans asset PGF)
        // price_button : GFX_eco_price_button (sans asset PGF)
        // export_button : GFX_eco_groups_button (sans asset PGF)
        this.resourcesListbox = ui.list(this, -14f, 312f, 262f, 336f, UiAnchor.UPPER_LEFT, 3f, 0f, 0f, rowUi -> new ResourceRow(rowUi, uiCatalog, textFormat, drawables, listener, this::select));
        this.detailLabels = new Label[DETAIL_KEYS.length];
        this.detailValues = new Label[DETAIL_KEYS.length];
        for (int i = 0; i < DETAIL_KEYS.length; i++) {
            this.detailLabels[i] = ui.label(this, DETAIL_KEYS[i], FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 35f, DETAIL_Y + i * DETAIL_PITCH, 130f, 24f, Align.topLeft, UiAnchor.UPPER_LEFT);
            String tip = "TIP_" + DETAIL_KEYS[i];
            ui.tooltip(this.detailLabels[i], listener, () -> ui.localise(tip));
            this.detailValues[i] = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 150f, DETAIL_Y + i * DETAIL_PITCH, 95f, 24f, Align.topRight, UiAnchor.UPPER_LEFT);
        }
        this.sortButton(listener, "MARKET_PRODUCTION", SORT_PRODUCTION, 24.75f);
        this.sortButton(listener, "MARKET_DEMAND", SORT_DEMAND, 106.75f);
        this.sortButton(listener, "MARKET_PRICE", SORT_PRICE, 188.75f);
    }

    void bind(NationalMarket market) {
        this.market = market;
        int count = market.count();
        int rows = 0;
        int group = -1;
        for (int position = 0; position < count; position++) {
            if (market.group(position) != group) {
                group = market.group(position);
                rows++;
            }
            rows++;
        }
        this.resourcesListbox.setRowCount(rows);
        this.sortGoods();
        int row = 0;
        group = -1;
        for (int slot = 0; slot < count; slot++) {
            int position = this.order[slot];
            if (market.group(position) != group) {
                group = market.group(position);
                this.resourcesListbox.row(row++).bindTitle(this.ui.localise(GROUP_TITLES[group]));
            }
            if (this.selectedGood < 0) {
                this.selectedGood = market.goodIndex(position);
            }
            this.resourcesListbox.row(row++).bindGood(market, position);
        }
        this.bindDetails();
    }

    private void sortButton(TooltipListener listener, String key, int sort, float x) {
        Button button = new Button(this.ui.skin(Skins.UI_ECONOMY), UiEconomySkin.Styles.Button.ECO_SORT_1_BTN);
        button.setSize(82.5f, 30f);
        this.ui.add(this, button, x, 278f, UiAnchor.UPPER_LEFT);
        this.ui.buttonLabel(button, key, FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.ui.tooltip(button, listener, () -> this.ui.localise("TIP_SORT_GOODS"));
        this.ui.onClick(button, () -> {
            this.sort = this.sort == sort ? SORT_NONE : sort;
            this.bind(this.market);
        });
    }

    private void sortGoods() {
        int count = this.market.count();
        this.order = Columns.fit(this.order, count);
        for (int position = 0; position < count; position++) {
            int slot = position - 1;
            while (slot >= 0 && this.market.group(this.order[slot]) == this.market.group(position) && this.key(this.order[slot]) < this.key(position)) {
                this.order[slot + 1] = this.order[slot];
                slot--;
            }
            this.order[slot + 1] = position;
        }
    }

    private float key(int position) {
        return switch (this.sort) {
            case SORT_PRODUCTION -> this.market.production(position);
            case SORT_DEMAND -> this.market.demand(position);
            case SORT_PRICE -> this.market.price(position);
            default -> 0f;
        };
    }

    int selectedPosition() {
        for (int position = 0; position < this.market.count(); position++) {
            if (this.market.goodIndex(position) == this.selectedGood) {
                return position;
            }
        }
        return -1;
    }

    private void select(int goodIndex) {
        this.selectedGood = goodIndex;
        this.bindDetails();
        this.onSelectionChanged.run();
    }

    private void bindDetails() {
        int position = this.selectedPosition();
        this.detailValues[0].setText(ResourceEntry.amount(this.textFormat, this.text, this.market.production(position)));
        this.detailValues[1].setText(ResourceEntry.amount(this.textFormat, this.text, this.market.imported(position)));
        this.detailValues[2].setText(ResourceEntry.amount(this.textFormat, this.text, this.market.exported(position)));
        this.detailValues[3].setText(ResourceEntry.amount(this.textFormat, this.text, this.market.demand(position)));
        this.detailValues[4].setText(ResourceEntry.amount(this.textFormat, this.text, this.market.stock(position)));
        this.detailValues[5].setText(this.textFormat.fixed(this.text, this.market.basePrice(position), 2));
    }
}
