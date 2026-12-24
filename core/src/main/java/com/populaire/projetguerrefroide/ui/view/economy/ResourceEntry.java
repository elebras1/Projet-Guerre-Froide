package com.populaire.projetguerrefroide.ui.view.economy;

import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.widget.TooltipListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.response.NationalMarket;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiEconomySkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

import java.util.function.IntConsumer;

public class ResourceEntry extends UiWindow {
    private final Button resourceBg;
    private final Image resourceIcon;
    private final Label supplyNumber;
    private final Label demandNumber;
    private final Label basePrice;
    private final Label currentPrice;
    private final Label availableNumber;
    private final TextFormat textFormat;
    private final EconomyDrawables drawables;
    private final CharArray text;
    private int goodIndex;
    private final UiCatalog uiCatalog;
    private float production;
    private float demand;
    private float price;
    private float basePriceValue;
    private float stock;

    public ResourceEntry(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, EconomyDrawables drawables, TooltipListener listener, IntConsumer onSelect) {
        super(ui, 231f, 48f);
        this.textFormat = textFormat;
        this.drawables = drawables;
        this.text = new CharArray(16);
        this.goodIndex = -1;
        Skin economySkin = ui.skin(Skins.UI_ECONOMY);
        Skin uiSkin = ui.skin(Skins.UI);
        this.resourceBg = ui.flatButton(this, economySkin, UiEconomySkin.Drawables.ECONOMY_GOODS_BG, 37f, -3f, UiAnchor.UPPER_LEFT);
        // background_color : GFX_resource_colors_io (sans asset PGF)
        this.resourceIcon = ui.image(this, uiSkin, UiSkin.Drawables.GOOD_NONE_SMALL, 46f, 9f, UiAnchor.UPPER_LEFT);
        this.supplyNumber = ui.label(this, "000", FontsSkin.Styles.Label.ARIAL12, 85f, 3f, 90f, 28f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.demandNumber = ui.label(this, "000", FontsSkin.Styles.Label.ARIAL12, 85f, 23f, 90f, 28f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.basePrice = ui.label(this, "000", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 188f, 6f, 58f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.currentPrice = ui.label(this, "000", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 188f, 6f, 58f, 28f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.availableNumber = ui.label(this, "000", FontsSkin.Styles.Label.ARIAL12, 188f, 27f, 63f, 28f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.basePrice.setVisible(false);
        this.resourceIcon.setTouchable(Touchable.disabled);
        ui.onClick(this.resourceBg, () -> onSelect.accept(this.goodIndex));
        this.uiCatalog = uiCatalog;
        ui.tooltip(this.resourceBg, listener, this::describe);
    }

    void bind(NationalMarket market, int position) {
        int goodIndex = market.goodIndex(position);
        if (goodIndex != this.goodIndex) {
            this.goodIndex = goodIndex;
            Drawable good = this.drawables.good(goodIndex);
            this.resourceIcon.setDrawable(good);
        }
        this.production = market.production(position);
        this.demand = market.demand(position);
        this.price = market.price(position);
        this.basePriceValue = market.basePrice(position);
        this.stock = market.stock(position);
        this.supplyNumber.setText(amount(this.textFormat, this.text, market.production(position)));
        this.demandNumber.setText(amount(this.textFormat, this.text, market.demand(position)));
        this.currentPrice.setText(this.textFormat.fixed(this.text, market.price(position), 2));
        this.availableNumber.setText(amount(this.textFormat, this.text, market.stock(position)));
    }

    private String describe() {
        CharArray out = new CharArray(128);
        out.append(this.uiCatalog.goodName(this.goodIndex));
        this.line(out, "MARKET_PRODUCTION", this.production);
        this.line(out, "MARKET_DEMAND", this.demand);
        this.line(out, "MARKET_STOCK", this.stock);
        this.line(out, "MARKET_PRICE", this.price);
        this.line(out, "MARKET_BASE_PRICE", this.basePriceValue);
        return out.toString();
    }

    private void line(CharArray out, String key, float value) {
        this.textFormat.fixed(this.text, value, 2);
        out.append('\n').append(this.ui.localise(key)).append(" : ").append(this.text);
    }

    static CharArray amount(TextFormat textFormat, CharArray text, float value) {
        if (Math.abs(value) >= 1000f) {
            return textFormat.compact(text, Math.round(value));
        }
        return textFormat.fixed(text, value, 1);
    }
}
