package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class OutlinerStandardEntry extends UiWindow {
    public static final int STYLE_NORMAL = 0;
    public static final int STYLE_SELECTED = 1;
    public static final int STYLE_GOOD = 2;
    public static final int STYLE_BAD = 3;
    private static final float TEXT_WIDTH = 195f;
    private static final float TEXT_GAP = 6f;
    private static final float FLAG_WIDTH = 20f;
    private static final float FLAG_HEIGHT = 13f;
    private final Button outlinerStandard;
    private final Image flag;
    private final Image activity;
    private final Drawable[] activities;
    private final Label entryText;
    private final Label infoText;
    private final Image outlinerHeader;
    private final Label headerText;
    private final Label.LabelStyle[] styles;
    private Runnable onSelect;
    private int style;
    private Drawable flagDrawable;
    private int activityFrame = -1;

    public OutlinerStandardEntry(UiBuilder ui) {
        super(ui, 218f, 18f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        this.outlinerStandard = ui.button(this, warSkin, UiWarSkin.Styles.Button.OUTLINER_STANDARD_BTN, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.entryText = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 30f, 0f, TEXT_WIDTH, 32f, Align.topRight, UiAnchor.UPPER_LEFT);
        this.infoText = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 30f, 0f, TEXT_WIDTH, 32f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.infoText.setEllipsis(true);
        this.flag = ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_ACTIVITY_1, 5f, 3f, UiAnchor.UPPER_LEFT);
        this.activity = ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_ACTIVITY_1, 7f, 1f, UiAnchor.UPPER_LEFT);
        this.outlinerHeader = ui.image(this, warSkin, UiWarSkin.Drawables.OUTLINER_HEADER, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.headerText = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 0f, 1f, 195f, 32f, Align.topRight, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.styles = new Label.LabelStyle[]{ui.font(FontsSkin.Styles.Label.ARIAL12), ui.font(FontsSkin.Styles.Label.ARIAL12_BOLD_YELLOW), ui.font(FontsSkin.Styles.Label.ARIAL12_GREEN), ui.font(FontsSkin.Styles.Label.ARIAL12_RED)};
        this.activities = WarDrawables.activities(warSkin);
        this.activity.setScaling(Scaling.fit);
        this.flag.setSize(FLAG_WIDTH, FLAG_HEIGHT);
        this.layout();
        this.flag.setVisible(false);
        this.activity.setVisible(false);
        this.onSelect = () -> {
        };
        ui.onClick(this.outlinerStandard, () -> this.onSelect.run());
    }

    public void setHeader(CharSequence text) {
        this.outlinerHeader.setVisible(true);
        this.headerText.setVisible(true);
        this.headerText.setText(text);
        this.outlinerStandard.setVisible(false);
        this.entryText.setVisible(false);
        this.infoText.setVisible(false);
        this.flag.setVisible(false);
        this.activity.setVisible(false);
    }

    public void setEntry(CharSequence info, CharSequence entry, int style) {
        this.outlinerHeader.setVisible(false);
        this.headerText.setVisible(false);
        this.outlinerStandard.setVisible(true);
        this.entryText.setVisible(true);
        this.infoText.setVisible(true);
        if (style != this.style) {
            this.style = style;
            this.infoText.setStyle(this.styles[style]);
            this.entryText.setStyle(this.styles[style]);
        }
        this.infoText.setText(info);
        this.entryText.setText(entry);
        this.infoText.setWidth(TEXT_WIDTH - this.entryText.getPrefWidth() - TEXT_GAP);
    }

    public void setFlag(Drawable flagDrawable) {
        this.activity.setVisible(false);
        this.flag.setVisible(true);
        if (flagDrawable != this.flagDrawable) {
            this.flagDrawable = flagDrawable;
            this.flag.setDrawable(flagDrawable);
            this.flag.setSize(FLAG_WIDTH, FLAG_HEIGHT);
        }
    }

    public void setActivity(int frame) {
        this.flag.setVisible(false);
        this.activity.setVisible(frame > 0);
        if (frame != this.activityFrame && frame > 0) {
            this.activityFrame = frame;
            this.activity.setDrawable(this.activities[frame]);
        }
    }

    public void setOnSelect(Runnable onSelect) {
        this.onSelect = onSelect;
    }
}
