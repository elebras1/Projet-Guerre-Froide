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

public class TemplateSingleItem extends UiWindow {
    private final Image brigadePhoto;
    private final Image counterType;
    private final GoodAmounts templateItems;
    private final Label name;
    private final Label str;
    private final Label org;
    private final Label unitMoneyCost;
    private final Label unitTimeCost;
    private final Label sa;
    private final Label def;
    private final Label speed;
    private final ProductionDrawables drawables;
    private final ProductionText text;
    private ProductionOverview production;
    private int type;

    public TemplateSingleItem(UiBuilder ui, ProductionDrawables drawables, ProductionText text, ProductionListener listener, LongConsumer onSelect) {
        super(ui, 574f, 78f);
        this.drawables = drawables;
        this.text = text;
        Skin productionSkin = ui.skin(Skins.UI_PRODUCTION);
        Button select = ui.button(this, productionSkin, UiProductionSkin.Styles.Button.DIVISION_TEMPLATE_BUTTON_BTN, 3f, 1f, UiAnchor.UPPER_LEFT);
        ui.onClick(select, () -> onSelect.accept(this.production.unitTypeId(this.type)));
        this.brigadePhoto = ui.image(this, productionSkin, UiProductionSkin.Drawables.MODEL_PHOTO_SMALL_EMPTY, 10f, 8f, UiAnchor.UPPER_LEFT);
        this.brigadePhoto.setTouchable(Touchable.disabled);
        this.counterType = ui.image(this, ui.skin(Skins.UI_WAR), UiWarSkin.Drawables.TEMP_UNIT_ICON, 70f, -5f, UiAnchor.UPPER_LEFT);
        this.counterType.setTouchable(Touchable.disabled);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 122f, 11f, 160f, 24f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.name.setEllipsis(true);
        this.templateItems = ui.add(this, new GoodAmounts(ui, drawables, text, 57f), 126f, 48f, UiAnchor.UPPER_LEFT);
        this.templateItems.setTouchable(Touchable.disabled);
        this.str = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 306f, 13f, 50f, 24f, Align.top, UiAnchor.UPPER_LEFT);
        this.org = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 377f, 13f, 30f, 24f, Align.top, UiAnchor.UPPER_LEFT);
        this.unitMoneyCost = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 435f, 13f, 50f, 24f, Align.top, UiAnchor.UPPER_LEFT);
        this.unitTimeCost = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 505f, 13f, 50f, 24f, Align.top, UiAnchor.UPPER_LEFT);
        this.sa = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 301f, 55f, 20f, 24f, Align.top, UiAnchor.UPPER_LEFT);
        this.def = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 355f, 55f, 20f, 24f, Align.top, UiAnchor.UPPER_LEFT);
        this.speed = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 447f, 55f, 30f, 24f, Align.top, UiAnchor.UPPER_LEFT);
        ui.tooltip(this, listener, () -> text.unitType(this.production, this.type));
    }

    void bind(ProductionOverview production, int type, boolean selected) {
        this.production = production;
        this.type = type;
        String unitType = production.unitName(type);
        this.brigadePhoto.setDrawable(this.drawables.smallPhoto(unitType));
        this.counterType.setDrawable(this.drawables.counter(unitType));
        this.name.setText(this.ui.localise(unitType));
        this.name.setStyle(this.ui.font(selected ? FontsSkin.Styles.Label.JOCKEY_14_YELLOW : FontsSkin.Styles.Label.JOCKEY_14));
        this.templateItems.bind(production, type);
        this.str.setText(this.text.number(production.crew(type)));
        this.org.setText(this.text.number(production.organisation(type)));
        this.unitMoneyCost.setText(this.text.compact(production.cost(type)));
        this.unitTimeCost.setText(this.text.number(production.days(type)));
        this.sa.setText(this.text.fixed(production.attack(type), 0));
        this.def.setText(this.text.fixed(production.defence(type), 0));
        this.speed.setText(this.text.fixed(production.speed(type), 0));
    }
}
