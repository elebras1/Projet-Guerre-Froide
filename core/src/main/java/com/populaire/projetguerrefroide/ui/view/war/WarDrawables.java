package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.ObjectMap;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;

public final class WarDrawables {
    private final Skin warSkin;
    private final ObjectMap<String, Drawable> counters = new ObjectMap<>();
    private final ObjectMap<String, Drawable> smallCounters = new ObjectMap<>();
    private final ObjectMap<String, Drawable> hulls = new ObjectMap<>();

    public WarDrawables(UiBuilder ui) {
        this.warSkin = ui.skin(Skins.UI_WAR);
    }

    public Drawable counter(String unitType) {
        return this.cached(this.counters, "counter_", unitType);
    }

    public Drawable smallCounter(String unitType) {
        return this.cached(this.smallCounters, "counter_small_", unitType);
    }

    public Drawable hull(String unitType) {
        return this.cached(this.hulls, "hull_small_", unitType);
    }

    static Drawable[] activities(Skin warSkin) {
        return new Drawable[]{null, warSkin.getDrawable(UiWarSkin.Drawables.UNIT_ACTIVITY_1), warSkin.getDrawable(UiWarSkin.Drawables.UNIT_ACTIVITY_2),
            warSkin.getDrawable(UiWarSkin.Drawables.UNIT_ACTIVITY_3), warSkin.getDrawable(UiWarSkin.Drawables.UNITSTATUS_DUGIN), warSkin.getDrawable(UiWarSkin.Drawables.UNIT_ACTIVITY_5)};
    }

    private Drawable cached(ObjectMap<String, Drawable> drawables, String prefix, String unitType) {
        Drawable drawable = drawables.get(unitType);
        if (drawable == null) {
            drawable = this.warSkin.getDrawable(prefix + unitType);
            drawables.put(unitType, drawable);
        }
        return drawable;
    }
}
