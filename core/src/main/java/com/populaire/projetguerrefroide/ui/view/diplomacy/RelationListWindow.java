package com.populaire.projetguerrefroide.ui.view.diplomacy;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiDiplomacySkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiScrollbarsSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class RelationListWindow extends UiWindow {
    private final Button sortbyNationButton;
    private final Button sortbyRelationButton;
    private final UiList<RelationEntry> domestictextRelationlist;

    public RelationListWindow(UiBuilder ui) {
        super(ui, 145f, 157f);
        Skin diplomacySkin = ui.skin(Skins.UI_DIPLOMACY);
        this.sortbyNationButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.NATION_RELATION_DIPLO_SORT_BTN, 2f, 20f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.sortbyNationButton, "DOMESTIC_NATION", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.sortbyRelationButton = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.NATION_RELATION_DIPLO_SORT_BTN, 62f, 20f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.sortbyRelationButton, "DOMESTIC_RELATION", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.domestictextRelationlist = ui.list(this, UiScrollbarsSkin.Styles.Scrollpane.SHORT, 3f, 38f, 139f, 140f, UiAnchor.UPPER_LEFT, 0f, 2f, 0f, RelationEntry::new);
    }

    public UiList<RelationEntry> list() {
        return this.domestictextRelationlist;
    }

    public void setSortCallbacks(Runnable byNation, Runnable byRelation, UiBuilder ui) {
        ui.onClick(this.sortbyNationButton, byNation);
        ui.onClick(this.sortbyRelationButton, byRelation);
    }
}
