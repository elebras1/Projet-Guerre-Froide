package com.populaire.projetguerrefroide.ui.view.event;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiEventSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class EventWindow extends UiWindow {
    public static final int MAX_OPTIONS = 4;
    private static final float WIDTH = 535f;
    private static final float HEIGHT = 531f;
    private static final float BACKGROUND_WIDTH = 540f;
    private static final float BACKGROUND_HEIGHT = 604f;
    private static final int BACKGROUND_FIXED_TOP = 452;
    private static final int BACKGROUND_FIXED_BOTTOM = 89;
    private static final int PAPER_OPTIONS = 2;
    private static final float OPTION_X = 43f;
    private static final float OPTION_Y = 452f;
    private static final float OPTION_STEP = 30f;
    private static final float OPTION_WIDTH = 452f;
    private static final float OPTION_NAME_Y = 19f;
    private static final float OPTION_NOTE_Y = 4f;
    private static final float OPTION_TEXT_HEIGHT = 24f;
    private static final float OPTION_NOTE_WIDTH = 190f;
    private final Image background;
    private final Image eventImages;
    private final Label title;
    private final Image bgEventClipStamp;
    private final Label deadline;
    private final UiList<EventText> description;
    private final Button[] options = new Button[MAX_OPTIONS];
    private final Label[] optionNames = new Label[MAX_OPTIONS];
    private final Label[] optionNotes = new Label[MAX_OPTIONS];

    public EventWindow(UiBuilder ui, EventWindowListener listener) {
        super(ui, WIDTH, HEIGHT);
        Skin eventSkin = ui.skin(Skins.UI_EVENT);
        this.background = ui.ninePatch(this, eventSkin, UiEventSkin.Drawables.BG_EVENT_2, 0, 0, BACKGROUND_FIXED_TOP, BACKGROUND_FIXED_BOTTOM,
            0f, 0f, BACKGROUND_WIDTH, BACKGROUND_HEIGHT, UiAnchor.UPPER_LEFT);
        this.eventImages = ui.add(this, new Image(), 33f, 47f, UiAnchor.UPPER_LEFT);
        this.title = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_16_PAPER, 125f, 19f, 285f, 24f, Align.top, UiAnchor.UPPER_LEFT);
        this.bgEventClipStamp = ui.image(this, eventSkin, UiEventSkin.Drawables.BG_EVENT_CLIP_STAMP, 2f, 15f, UiAnchor.UPPER_LEFT);
        this.deadline = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 48f, 425f, 432f, 18f, Align.left, UiAnchor.UPPER_LEFT);
        this.description = ui.list(this, 48f, 270f, 432f, 150f, UiAnchor.UPPER_LEFT, 0f, 6f, 2f, EventText::new);
        this.eventImages.setSize(474f, 183f);
        this.eventImages.setTouchable(Touchable.disabled);
        this.description.setRowCount(1);
        for (int o = 0; o < MAX_OPTIONS; o++) {
            int option = o;
            float y = OPTION_Y + o * OPTION_STEP;
            this.options[o] = ui.button(this, eventSkin, UiEventSkin.Styles.Button.BG_EVENT_BUTTON_BTN, OPTION_X, y, UiAnchor.UPPER_LEFT);
            this.optionNames[o] = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, OPTION_X + 12f, y + OPTION_NAME_Y,
                OPTION_WIDTH - OPTION_NOTE_WIDTH - 24f, OPTION_TEXT_HEIGHT, Align.left, UiAnchor.UPPER_LEFT);
            this.optionNotes[o] = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, OPTION_X + OPTION_WIDTH - OPTION_NOTE_WIDTH - 12f,
                y + OPTION_NOTE_Y, OPTION_NOTE_WIDTH, OPTION_TEXT_HEIGHT, Align.right, UiAnchor.UPPER_LEFT);
            this.optionNames[o].setTouchable(Touchable.disabled);
            this.optionNotes[o].setTouchable(Touchable.disabled);
            ui.onClick(this.options[o], () -> listener.onEventOptionClicked(this, option));
        }
        ui.draggable(this);
    }

    public void show(String title, Drawable picture, String description, String deadline, int optionCount) {
        this.title.setText(title);
        this.eventImages.setDrawable(picture);
        this.description.row(0).setText(description);
        this.description.setScrollY(0f);
        this.deadline.setText(deadline);
        for (int o = 0; o < MAX_OPTIONS; o++) {
            boolean visible = o < optionCount;
            this.options[o].setVisible(visible);
            this.optionNames[o].setVisible(visible);
            this.optionNotes[o].setVisible(visible);
        }
        float extra = Math.max(0, optionCount - PAPER_OPTIONS) * OPTION_STEP;
        float top = this.getY() + this.getHeight();
        this.background.setHeight(BACKGROUND_HEIGHT + extra);
        this.setHeight(HEIGHT + extra);
        this.setY(top - this.getHeight());
    }

    public void setOption(int option, String name, String note) {
        this.optionNames[option].setText(name);
        this.optionNotes[option].setText(note);
    }
}
