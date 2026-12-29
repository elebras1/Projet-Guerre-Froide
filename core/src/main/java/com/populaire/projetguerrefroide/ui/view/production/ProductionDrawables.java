package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.ObjectMap;
import com.populaire.projetguerrefroide.protocol.catalog.Catalog;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.view.war.WarDrawables;
import com.populaire.projetguerrefroide.ui.widget.SkinDrawables;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;

public final class ProductionDrawables {
    private final Skin productionSkin;
    private final WarDrawables warDrawables;
    private final ObjectMap<String, Drawable> photos = new ObjectMap<>();
    private final ObjectMap<String, Drawable> smallPhotos = new ObjectMap<>();
    private final ObjectMap<String, Drawable> hulls = new ObjectMap<>();
    private final Drawable[] goods;

    public ProductionDrawables(UiBuilder ui, Catalog catalog) {
        this.productionSkin = ui.skin(Skins.UI_PRODUCTION);
        this.warDrawables = new WarDrawables(ui);
        Skin uiSkin = ui.skin(Skins.UI);
        Drawable noGood = uiSkin.getDrawable(UiSkin.Drawables.GOOD_NONE_SMALL);
        this.goods = new Drawable[catalog.goods().size()];
        for (int good = 0; good < this.goods.length; good++) {
            this.goods[good] = SkinDrawables.optional(uiSkin, "good_" + catalog.goods().nameId(good) + "_small", noGood);
        }
    }

    Drawable photo(String unitType) {
        return this.cached(this.photos, unitType, "unit_", "");
    }

    Drawable smallPhoto(String unitType) {
        return this.cached(this.smallPhotos, unitType, "unit_", "_small");
    }

    Drawable hull(String unitType) {
        return this.cached(this.hulls, unitType, "hull_", "");
    }

    Drawable counter(String unitType) {
        return this.warDrawables.counter(unitType);
    }

    Drawable smallCounter(String unitType) {
        return this.warDrawables.smallCounter(unitType);
    }

    Drawable good(int goodIndex) {
        return this.goods[goodIndex];
    }

    private Drawable cached(ObjectMap<String, Drawable> drawables, String unitType, String prefix, String suffix) {
        Drawable drawable = drawables.get(unitType);
        if (drawable == null) {
            drawable = this.productionSkin.getDrawable(prefix + unitType + suffix);
            drawables.put(unitType, drawable);
        }
        return drawable;
    }
}
