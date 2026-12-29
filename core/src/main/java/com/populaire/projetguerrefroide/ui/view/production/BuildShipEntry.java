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

public class BuildShipEntry extends UiWindow {
    private final Image shipPhoto;
    private final Image counterType;
    private final GoodAmounts weapons;
    private final Label name;
    private final Label crew;
    private final Label money;
    private final Label time;
    private final ProductionDrawables drawables;
    private final ProductionText text;
    private ProductionOverview production;
    private int type;

    public BuildShipEntry(UiBuilder ui, ProductionDrawables drawables, ProductionText text, ProductionListener listener, LongConsumer onSelect) {
        super(ui, 574f, 78f);
        this.drawables = drawables;
        this.text = text;
        Skin productionSkin = ui.skin(Skins.UI_PRODUCTION);
        Button select = ui.button(this, productionSkin, UiProductionSkin.Styles.Button.NAVAL_MAIN_PLATE_BTN, 3f, 1f, UiAnchor.UPPER_LEFT);
        ui.onClick(select, () -> onSelect.accept(this.production.unitTypeId(this.type)));
        this.shipPhoto = ui.image(this, productionSkin, UiProductionSkin.Drawables.MODEL_PHOTO_SMALL_EMPTY, 10f, 8f, UiAnchor.UPPER_LEFT);
        this.shipPhoto.setTouchable(Touchable.disabled);
        this.counterType = ui.image(this, ui.skin(Skins.UI_WAR), UiWarSkin.Drawables.TEMP_UNIT_ICON, 70f, -5f, UiAnchor.UPPER_LEFT);
        this.counterType.setTouchable(Touchable.disabled);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.NAVAL_BTN_UP_BTN, 544f, 9f, UiAnchor.UPPER_LEFT).setVisible(false);
        ui.button(this, productionSkin, UiProductionSkin.Styles.Button.NAVAL_BTN_DOWN_BTN, 544f, 53f, UiAnchor.UPPER_LEFT).setVisible(false);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 120f, 10f, 156f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.name.setEllipsis(true);
        this.crew = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 278f, 10f, 116f, 14f, Align.top, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.money = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 380f, 10f, 100f, 10f, Align.top, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.time = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 450f, 10f, 100f, 10f, Align.top, UiAnchor.UPPER_LEFT, 4f, 2f);
        this.weapons = ui.add(this, new GoodAmounts(ui, drawables, text, 80f), 126f, 48f, UiAnchor.UPPER_LEFT);
        this.weapons.setTouchable(Touchable.disabled);
        ui.tooltip(this, listener, () -> text.unitType(this.production, this.type));
    }

    void bind(ProductionOverview production, int type, boolean selected) {
        this.production = production;
        this.type = type;
        String unitType = production.unitName(type);
        this.shipPhoto.setDrawable(this.drawables.smallPhoto(unitType));
        this.counterType.setDrawable(this.drawables.counter(unitType));
        this.name.setText(this.ui.localise(unitType));
        this.name.setStyle(this.ui.font(selected ? FontsSkin.Styles.Label.JOCKEY_14_YELLOW : FontsSkin.Styles.Label.JOCKEY_14));
        this.weapons.bind(production, type);
        this.crew.setText(this.text.number(production.crew(type)));
        this.money.setText(this.text.compact(production.cost(type)));
        this.time.setText(this.text.number(production.days(type)));
    }
}
