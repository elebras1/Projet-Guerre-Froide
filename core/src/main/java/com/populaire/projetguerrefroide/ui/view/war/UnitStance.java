package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class UnitStance extends UiWindow {
    private static final float STANCE_HEIGHT = 24f;
    private static final float CHANGE_STEP = 25f;
    private final Button stance;
    private final Label stanceLabel;
    private final UiList<StanceChange> changes;
    private Runnable onStance;

    public UnitStance(UiBuilder ui) {
        super(ui, 374f, STANCE_HEIGHT);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        this.stance = ui.button(this, warSkin, UiWarSkin.Styles.Button.UV_OBJECTIVE_BTN, 0f, -1f, UiAnchor.UPPER_LEFT);
        this.stanceLabel = ui.buttonLabel(this.stance, "", FontsSkin.Styles.Label.ARIAL12_BOLD);
        ui.shortcut(this, this.stance, Input.Keys.S);
        this.changes = ui.list(this, 0f, STANCE_HEIGHT, 374f, 22f, UiAnchor.UPPER_LEFT, CHANGE_STEP - 22f, 0f, 0f, StanceChange::new);
        this.changes.setScrollStep(CHANGE_STEP);
        this.changes.setVisible(false);
        this.onStance = () -> {
        };
        ui.onClick(this.stance, () -> this.onStance.run());
    }

    public void setStance(CharSequence text) {
        this.stanceLabel.setText(text);
    }

    public UiList<StanceChange> changes() {
        return this.changes;
    }

    public boolean changesOpen() {
        return this.changes.isVisible();
    }

    public void showChanges(int count, float maximumHeight) {
        float height = Math.min(count * CHANGE_STEP, maximumHeight);
        this.changes.setVisible(count > 0);
        this.changes.setHeight(height);
        this.setHeight(STANCE_HEIGHT + (count > 0 ? height : 0f));
        this.layout();
    }

    public void hideChanges() {
        this.changes.setVisible(false);
        this.setHeight(STANCE_HEIGHT);
        this.layout();
    }

    public void onStance(Runnable onStance) {
        this.onStance = onStance;
    }
}
