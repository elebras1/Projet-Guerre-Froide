package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class MapCounter extends UiWindow {
    public static final float CLOSE_SIZE = 40f;
    public static final float FAR_SIZE = 28f;
    private static final float NUMBER_WIDTH = 22f;
    private static final float NUMBER_DIGIT_WIDTH = 7f;
    private static final float NUMBER_PADDING = 8f;
    private static final float NUMBER_HEIGHT = 16f;
    private static final float ACTIVITY_SIZE = 16f;
    private static final Color SELECTED = new Color(0f, 1f, 0f, 1f);
    private final Image plate;
    private final Image symbol;
    private final Image division;
    private final Image selection;
    private final Image number;
    private final Label count;
    private final Image activity;
    private final Drawable closePlate;
    private final Drawable farPlate;
    private final Drawable closeDivision;
    private final Drawable farDivision;
    private final Drawable closeSelection;
    private final Drawable farSelection;
    private final Drawable[] activities;
    private final Color tint = new Color();
    private int stack = -1;
    private long content = -1;
    private Runnable onSelect;
    private Runnable onEnter;
    private Runnable onExit;

    public MapCounter(UiBuilder ui) {
        super(ui, 0f, 0f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        this.closePlate = warSkin.getDrawable(UiWarSkin.Drawables.MAP_COUNTER_PLATE);
        this.farPlate = warSkin.getDrawable(UiWarSkin.Drawables.MAP_COUNTER_PLATE_SMALL);
        this.closeDivision = warSkin.getDrawable(UiWarSkin.Drawables.MAP_COUNTER_SIZE);
        this.farDivision = warSkin.getDrawable(UiWarSkin.Drawables.MAP_COUNTER_SIZE_SMALL);
        this.closeSelection = warSkin.getDrawable(UiWarSkin.Drawables.MAP_COUNTER_SELECTION);
        this.farSelection = warSkin.getDrawable(UiWarSkin.Drawables.MAP_COUNTER_SELECTION_SMALL);
        this.activities = WarDrawables.activities(warSkin);
        this.plate = ui.image(this, warSkin, UiWarSkin.Drawables.MAP_COUNTER_PLATE, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.symbol = ui.image(this, warSkin, UiWarSkin.Drawables.COUNTER_LIGHT_INFANTRY, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.division = ui.image(this, warSkin, UiWarSkin.Drawables.MAP_COUNTER_SIZE, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.selection = ui.image(this, warSkin, UiWarSkin.Drawables.MAP_COUNTER_SELECTION, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.number = ui.image(this, warSkin, UiWarSkin.Drawables.MAP_COUNTER_NUMBER, -NUMBER_WIDTH / 2f, -NUMBER_HEIGHT / 2f, UiAnchor.CENTER_DOWN);
        this.count = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, -NUMBER_WIDTH / 2f, -NUMBER_HEIGHT / 2f, NUMBER_WIDTH, NUMBER_HEIGHT, Align.center, UiAnchor.CENTER_DOWN);
        this.activity = ui.image(this, warSkin, UiWarSkin.Drawables.UNIT_ACTIVITY_1, -ACTIVITY_SIZE / 2f, -ACTIVITY_SIZE / 2f, UiAnchor.UPPER_RIGHT);
        this.number.setSize(NUMBER_WIDTH, NUMBER_HEIGHT);
        this.activity.setSize(ACTIVITY_SIZE, ACTIVITY_SIZE);
        this.selection.setColor(SELECTED);
        this.symbol.setTouchable(Touchable.disabled);
        this.division.setTouchable(Touchable.disabled);
        this.selection.setTouchable(Touchable.disabled);
        this.number.setTouchable(Touchable.disabled);
        this.count.setTouchable(Touchable.disabled);
        this.activity.setTouchable(Touchable.disabled);
        this.onSelect = () -> {
        };
        this.onEnter = () -> {
        };
        this.onExit = () -> {
        };
        this.plate.addListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (button != Input.Buttons.LEFT) {
                    return false;
                }
                MapCounter.this.onSelect.run();
                return true;
            }

            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (pointer == -1) {
                    MapCounter.this.onEnter.run();
                }
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (pointer == -1) {
                    MapCounter.this.onExit.run();
                }
            }
        });
    }

    @Override
    public void layout() {
        super.layout();
        this.number.setX((this.getWidth() - this.number.getWidth()) / 2f);
        this.count.setX((this.getWidth() - this.count.getWidth()) / 2f);
    }

    public int stack() {
        return this.stack;
    }

    public boolean shows(int stack, long content) {
        return this.stack == stack && this.content == content;
    }

    public void setCounter(int stack, long content, Drawable symbol, int colour, CharSequence badge, boolean selected, int activity, boolean fleet) {
        this.stack = stack;
        this.content = content;
        this.symbol.setDrawable(symbol);
        Color.rgba8888ToColor(this.tint, colour);
        this.plate.setColor(this.tint);
        this.division.setVisible(!fleet);
        this.selection.setVisible(selected);
        this.number.setVisible(badge.length() > 0);
        this.count.setVisible(badge.length() > 0);
        this.count.setText(badge);
        float width = Math.max(NUMBER_WIDTH, badge.length() * NUMBER_DIGIT_WIDTH + NUMBER_PADDING);
        this.number.setWidth(width);
        this.count.setWidth(width);
        this.invalidate();
        this.activity.setVisible(activity > 0);
        this.activity.setDrawable(this.activities[activity]);
    }

    public void resize(boolean close) {
        float size = close ? CLOSE_SIZE : FAR_SIZE;
        if (size == this.getWidth()) {
            return;
        }
        this.setSize(size, size);
        this.plate.setDrawable(close ? this.closePlate : this.farPlate);
        this.division.setDrawable(close ? this.closeDivision : this.farDivision);
        this.selection.setDrawable(close ? this.closeSelection : this.farSelection);
        this.plate.setSize(size, size);
        this.symbol.setSize(size, size);
        this.division.setSize(size, size);
        this.selection.setSize(size, size);
        this.layout();
    }

    public void onSelect(Runnable onSelect) {
        this.onSelect = onSelect;
    }

    public void onHover(Runnable onEnter, Runnable onExit) {
        this.onEnter = onEnter;
        this.onExit = onExit;
    }
}
