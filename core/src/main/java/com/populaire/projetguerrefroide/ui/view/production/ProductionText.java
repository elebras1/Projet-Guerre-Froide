package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;

public final class ProductionText {
    private final UiBuilder ui;
    private final UiCatalog uiCatalog;
    private final TextFormat textFormat;
    private final CharArray text = new CharArray(64);

    public ProductionText(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat) {
        this.ui = ui;
        this.uiCatalog = uiCatalog;
        this.textFormat = textFormat;
    }

    CharArray number(int value) {
        this.text.clear();
        return this.text.append(value);
    }

    CharArray compact(double value) {
        this.text.clear();
        return this.textFormat.compact(this.text, Math.round(value));
    }

    CharArray fixed(double value, int decimals) {
        this.text.clear();
        return this.textFormat.appendFixed(this.text, value, decimals);
    }

    CharArray percent(double share) {
        this.text.clear();
        return this.textFormat.appendPercent(this.text, share, 0);
    }

    String goodName(int goodIndex) {
        return this.uiCatalog.goodName(goodIndex);
    }

    CharArray deployment(ProductionOverview production, int force) {
        this.text.clear();
        int province = production.deploymentProvince(force);
        return this.text.append(province < 0 ? this.ui.localise("PRODUCTION_NO_BASE") : this.uiCatalog.provinceName(province));
    }

    CharArray labelledDeployment(ProductionOverview production, int force) {
        int province = production.deploymentProvince(force);
        if (province < 0) {
            return this.deployment(production, force);
        }
        this.text.clear();
        return this.text.append(this.ui.localise("PRODUCTION_DEPLOYMENT")).append(" : ").append(this.uiCatalog.provinceName(province));
    }

    String labelled(String key, CharSequence value) {
        return new CharArray(64).append(this.ui.localise(key)).append(" : ").append(value).toString();
    }

    String unitType(ProductionOverview production, int type) {
        CharArray out = new CharArray(512);
        out.append(this.ui.localise(production.unitName(type)));
        this.statistic(out, "PRODUCTION_ATTACK", production.attack(type));
        this.statistic(out, "PRODUCTION_DEFENCE", production.defence(type));
        this.statistic(out, "PRODUCTION_ORGANISATION", production.organisation(type));
        this.statistic(out, "PRODUCTION_SPEED", production.speed(type));
        this.statistic(out, "PRODUCTION_CREW", production.crew(type));
        out.append("\n\n").append(this.ui.localise("PRODUCTION_GOODS_REQUIRED"));
        for (int position = 0; position < production.goodCount(type); position++) {
            out.append('\n').append(this.uiCatalog.goodName(production.good(type, position))).append(" : ");
            this.textFormat.appendFixed(out, production.goodAmount(type, position), 0);
        }
        out.append("\n\n").append(this.ui.localise("PRODUCTION_UPKEEP"));
        for (int position = 0; position < production.upkeepGoodCount(type); position++) {
            out.append('\n').append(this.uiCatalog.goodName(production.upkeepGood(type, position))).append(" : ");
            this.textFormat.appendFixed(out, production.upkeepGoodAmount(type, position), 2);
        }
        return out.toString();
    }

    String order(ProductionOverview production, int order) {
        CharArray out = new CharArray(192);
        out.append(this.ui.localise(production.orderName(order))).append('\n').append(this.ui.localise("PRODUCTION_GOODS_DELIVERED"));
        for (int position = 0; position < production.orderGoodCount(order); position++) {
            out.append('\n').append(this.uiCatalog.goodName(production.orderGood(order, position))).append(" : ");
            this.textFormat.appendFixed(out, production.orderGoodDelivered(order, position), 0).append(" / ");
            this.textFormat.appendFixed(out, production.orderGoodOrdered(order, position), 0);
        }
        return out.toString();
    }

    private void statistic(CharArray out, String key, float value) {
        out.append('\n').append(this.ui.localise(key)).append(" : ");
        this.textFormat.appendFixed(out, value, 0);
    }
}
