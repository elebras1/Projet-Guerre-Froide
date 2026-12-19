package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class OrderTargets extends UiWindow {
    private static final float WIDTH = 400f;
    private static final float BORDER_HEIGHT = 14f;
    private static final float TITLE_HEIGHT = 29f;
    private static final float BODY_TOP = BORDER_HEIGHT + TITLE_HEIGHT;
    private static final float LIST_LEFT = 13f;
    private static final float GROOVE_TOP = 5f;
    private static final float GROOVE_BOTTOM = 9f;
    private static final float ROW_STEP = 25f;
    private static final float ROW_HEIGHT = 22f;
    private static final int VISIBLE_ROWS = 10;
    private final Image body;
    private final Label title;
    private final UiList<StanceChange> targets;

    public OrderTargets(UiBuilder ui) {
        super(ui, WIDTH, BODY_TOP + GROOVE_TOP + ROW_HEIGHT + GROOVE_BOTTOM);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        ui.regionImage(this, warSkin, UiWarSkin.Drawables.UNITPANEL_STATUS_BG, 0, 0, 400, 14, 0f, 0f, UiAnchor.UPPER_LEFT);
        ui.regionImage(this, warSkin, UiWarSkin.Drawables.UNITPANEL_STANCES_BG, 0, 1, 400, 29, 0f, BORDER_HEIGHT, UiAnchor.UPPER_LEFT);
        this.body = ui.regionNinePatch(this, warSkin, UiWarSkin.Drawables.UNITPANEL_STANCES_BG, 0, 46, 400, 114, 16, 20, 0f, BODY_TOP, UiAnchor.UPPER_LEFT);
        this.title = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, LIST_LEFT, BORDER_HEIGHT + 5f, StanceChange.WIDTH, 17f, Align.top, UiAnchor.UPPER_LEFT);
        this.targets = ui.list(this, LIST_LEFT, BODY_TOP + GROOVE_TOP, StanceChange.WIDTH, ROW_HEIGHT, UiAnchor.UPPER_LEFT, ROW_STEP - ROW_HEIGHT, 0f, 0f, StanceChange::new);
        this.targets.setScrollStep(ROW_STEP);
    }

    public UiList<StanceChange> targets() {
        return this.targets;
    }

    public void fit(CharSequence title, int count, float left, float top) {
        float listHeight = Math.min(count, VISIBLE_ROWS) * ROW_STEP - (ROW_STEP - ROW_HEIGHT);
        this.title.setText(title);
        this.targets.setHeight(listHeight);
        this.body.setHeight(GROOVE_TOP + listHeight + GROOVE_BOTTOM);
        this.setHeight(BODY_TOP + this.body.getHeight());
        this.setPosition(left, top - this.getHeight());
        this.layout();
    }
}
