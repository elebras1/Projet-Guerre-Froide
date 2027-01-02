package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class Outliner extends UiWindow {
    private static final float LIST_TOP = 77f;
    private static final float LIST_MAX_HEIGHT = 216f;
    private static final float BOTTOM_HEIGHT = 18f;
    private final Image outlinerTop;
    private final Button outlinerViewLandunits;
    private final Button outlinerViewAirunits;
    private final Button outlinerViewNavalunits;
    private final Button outlinerViewLandcombat;
    private final Button outlinerViewAircombat;
    private final Button outlinerViewNavalcombat;
    private final Button outlinerViewBombonus;
    private final Button outlinerViewBombonthem;
    private final Button outlinerViewAo;
    private final Button outlinerViewSpy;
    private final Button outlinerViewRevolts;
    private final Button outlinerViewTheatre;
    private final Button outlinerViewDeployment;
    private final Button outlinerViewBuilding;
    private final UiList<OutlinerStandardEntry> outlinerList;
    private final Image outlinerBottom;

    public Outliner(UiBuilder ui) {
        super(ui, 228f, 79f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        this.outlinerTop = ui.image(this, warSkin, UiWarSkin.Drawables.OUTLINER_TOP, 0f, 10f, UiAnchor.UPPER_LEFT);
        this.outlinerViewLandunits = ui.button(this, warSkin, UiWarSkin.Styles.Button.OUTLINER_VIEW_LANDUNITS_TGL, 6f, 14f, UiAnchor.UPPER_LEFT);
        this.outlinerViewAirunits = ui.button(this, warSkin, UiWarSkin.Styles.Button.OUTLINER_VIEW_AIRUNITS_TGL, 28f, 14f, UiAnchor.UPPER_LEFT);
        this.outlinerViewNavalunits = ui.button(this, warSkin, UiWarSkin.Styles.Button.OUTLINER_VIEW_NAVALUNITS_TGL, 51f, 14f, UiAnchor.UPPER_LEFT);
        this.outlinerViewLandcombat = ui.button(this, warSkin, UiWarSkin.Styles.Button.OUTLINER_VIEW_LANDCOMBAT_TGL, 69f, 14f, UiAnchor.UPPER_LEFT);
        this.outlinerViewAircombat = ui.button(this, warSkin, UiWarSkin.Styles.Button.OUTLINER_VIEW_AIRCOMBAT_TGL, 90f, 14f, UiAnchor.UPPER_LEFT);
        this.outlinerViewNavalcombat = ui.button(this, warSkin, UiWarSkin.Styles.Button.OUTLINER_VIEW_NAVALCOMBAT_TGL, 111f, 14f, UiAnchor.UPPER_LEFT);
        this.outlinerViewBombonus = ui.button(this, warSkin, UiWarSkin.Styles.Button.OUTLINER_VIEW_BOMBUS_TGL, 133f, 14f, UiAnchor.UPPER_LEFT);
        this.outlinerViewBombonthem = ui.button(this, warSkin, UiWarSkin.Styles.Button.OUTLINER_VIEW_BOMBTHEM_TGL, 155f, 14f, UiAnchor.UPPER_LEFT);
        this.outlinerViewAo = ui.button(this, warSkin, UiWarSkin.Styles.Button.OUTLINER_VIEW_OBJECTIVES_TGL, 176f, 14f, UiAnchor.UPPER_LEFT);
        this.outlinerViewSpy = ui.button(this, warSkin, UiWarSkin.Styles.Button.OUTLINER_VIEW_SPY_TGL, 6f, 28f, UiAnchor.UPPER_LEFT);
        this.outlinerViewRevolts = ui.button(this, warSkin, UiWarSkin.Styles.Button.OUTLINER_VIEW_REVOLTS_TGL, 28f, 28f, UiAnchor.UPPER_LEFT);
        this.outlinerViewTheatre = ui.button(this, warSkin, UiWarSkin.Styles.Button.OUTLINER_VIEW_THEATRE_TGL, 51f, 28f, UiAnchor.UPPER_LEFT);
        this.outlinerViewDeployment = ui.button(this, warSkin, UiWarSkin.Styles.Button.OUTLINER_VIEW_DEPLOYMENT_TGL, 69f, 28f, UiAnchor.UPPER_LEFT);
        this.outlinerViewBuilding = ui.button(this, warSkin, UiWarSkin.Styles.Button.OUTLINER_VIEW_BUILDING_TGL, 90f, 28f, UiAnchor.UPPER_LEFT);
        this.outlinerList = ui.list(this, 0f, LIST_TOP, 230f, LIST_MAX_HEIGHT, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, OutlinerStandardEntry::new);
        this.outlinerBottom = ui.image(this, warSkin, UiWarSkin.Drawables.OUTLINER_BOTTOM, 0f, -BOTTOM_HEIGHT, UiAnchor.LOWER_LEFT);
        this.outlinerList.setScrollStep(18f);
        this.outlinerViewAircombat.setVisible(false);
        this.outlinerViewBombonus.setVisible(false);
        this.outlinerViewBombonthem.setVisible(false);
        this.outlinerViewAo.setVisible(false);
        this.outlinerViewSpy.setVisible(false);
        this.outlinerViewRevolts.setVisible(false);
        this.outlinerViewDeployment.setVisible(false);
        this.outlinerViewBuilding.setVisible(false);
        this.outlinerViewLandunits.setChecked(true);
        this.outlinerViewAirunits.setChecked(true);
        this.outlinerViewNavalunits.setChecked(true);
        this.outlinerViewLandcombat.setChecked(true);
        this.outlinerViewNavalcombat.setChecked(true);
        this.outlinerViewTheatre.setChecked(true);
    }

    public UiList<OutlinerStandardEntry> entries() {
        return this.outlinerList;
    }

    public void fitRows(float rowsHeight) {
        float listHeight = Math.min(rowsHeight, LIST_MAX_HEIGHT);
        this.outlinerList.setHeight(listHeight);
        this.setHeight(LIST_TOP + listHeight + BOTTOM_HEIGHT);
        this.layout();
    }

    public boolean showsFormations() {
        return this.outlinerViewLandunits.isChecked();
    }

    public boolean showsFleets() {
        return this.outlinerViewNavalunits.isChecked();
    }

    public boolean showsWings() {
        return this.outlinerViewAirunits.isChecked();
    }

    public boolean showsBattles() {
        return this.outlinerViewLandcombat.isChecked();
    }

    public boolean showsNavalBattles() {
        return this.outlinerViewNavalcombat.isChecked();
    }

    public boolean showsFronts() {
        return this.outlinerViewTheatre.isChecked();
    }

    public void onFilterChange(Runnable action) {
        this.ui.onChange(this.outlinerViewLandunits, action);
        this.ui.onChange(this.outlinerViewAirunits, action);
        this.ui.onChange(this.outlinerViewNavalunits, action);
        this.ui.onChange(this.outlinerViewLandcombat, action);
        this.ui.onChange(this.outlinerViewNavalcombat, action);
        this.ui.onChange(this.outlinerViewTheatre, action);
    }
}
