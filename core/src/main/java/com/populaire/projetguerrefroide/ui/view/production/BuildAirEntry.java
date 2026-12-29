package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProductionSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

import java.util.function.LongConsumer;

public class BuildAirEntry extends UiWindow {
    private final Image planePhoto;
    private final Image counterType;
    private final GoodAmounts goods;
    private final Label name;
    private final Label mp;
    private final Label org;
    private final Label moneyCost;
    private final Label time;
    private final Label airA;
    private final Label airD;
    private final Label speed;
    private final ProductionDrawables drawables;
    private final ProductionText text;
    private ProductionOverview production;
    private int type;

    public BuildAirEntry(UiBuilder ui, ProductionDrawables drawables, ProductionText text, ProductionListener listener, LongConsumer onSelect) {
        super(ui, 571f, 78f);
        this.drawables = drawables;
        this.text = text;
        Skin productionSkin = ui.skin(Skins.UI_PRODUCTION);
        Button select = ui.button(this, productionSkin, UiProductionSkin.Styles.Button.AIR_BRIGADE_PLATE_BTN, 0f, 0f, UiAnchor.UPPER_LEFT);
        ui.onClick(select, () -> onSelect.accept(this.production.unitTypeId(this.type)));
        this.planePhoto = ui.image(this, productionSkin, UiProductionSkin.Drawables.MODEL_PHOTO_SMALL_EMPTY, 7f, 7f, UiAnchor.UPPER_LEFT);
        this.planePhoto.setTouchable(Touchable.disabled);
        this.counterType = ui.image(this, ui.skin(Skins.UI_WAR), UiWarSkin.Drawables.TEMP_UNIT_ICON, 67f, -6f, UiAnchor.UPPER_LEFT);
        this.counterType.setTouchable(Touchable.disabled);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 119f, 10f, 160f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.name.setEllipsis(true);
        this.mp = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 298f, 10f, 50f, 10f, Align.top, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.org = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 361f, 10f, 50f, 10f, Align.top, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.moneyCost = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 413f, 10f, 75f, 10f, Align.top, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.time = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 488f, 10f, 65f, 10f, Align.top, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.airA = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 177f, 54f, 15f, 10f, Align.top, UiAnchor.UPPER_LEFT);
        this.airD = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 231f, 54f, 15f, 10f, Align.top, UiAnchor.UPPER_LEFT);
        this.speed = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 285f, 54f, 15f, 10f, Align.top, UiAnchor.UPPER_LEFT);
        this.goods = ui.add(this, new GoodAmounts(ui, drawables, text, 53f), 306f, 48f, UiAnchor.UPPER_LEFT);
        this.goods.setTouchable(Touchable.disabled);
        ui.tooltip(this, listener, () -> text.unitType(this.production, this.type));
    }

    void bind(ProductionOverview production, int type, boolean selected) {
        this.production = production;
        this.type = type;
        String unitType = production.unitName(type);
        this.planePhoto.setDrawable(this.drawables.smallPhoto(unitType));
        this.counterType.setDrawable(this.drawables.counter(unitType));
        this.name.setText(this.ui.localise(unitType));
        this.name.setStyle(this.ui.font(selected ? FontsSkin.Styles.Label.JOCKEY_14_YELLOW : FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE));
        this.goods.bind(production, type);
        this.mp.setText(this.text.number(production.crew(type)));
        this.org.setText(this.text.number(production.organisation(type)));
        this.moneyCost.setText(this.text.compact(production.cost(type)));
        this.time.setText(this.text.number(production.days(type)));
        this.airA.setText(this.text.fixed(production.attack(type), 0));
        this.airD.setText(this.text.fixed(production.defence(type), 0));
        this.speed.setText(this.text.fixed(production.speed(type), 0));
    }
}
