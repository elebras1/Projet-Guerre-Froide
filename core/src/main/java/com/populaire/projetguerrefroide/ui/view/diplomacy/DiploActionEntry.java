package com.populaire.projetguerrefroide.ui.view.diplomacy;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiDiplomacySkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class DiploActionEntry extends UiWindow {
    private static final float DISABLED_ALPHA = 0.45f;
    private final Button buttonDiploaction;
    private final Label actionName;
    private Runnable onSelect;
    private Runnable onHover;
    private boolean enabled;

    public DiploActionEntry(UiBuilder ui) {
        super(ui, 220f, 20f);
        Skin diplomacySkin = ui.skin(Skins.UI_DIPLOMACY);
        this.buttonDiploaction = ui.button(this, diplomacySkin, UiDiplomacySkin.Styles.Button.DIPLOMACY_ACTION_BTN, 20f, 0f, UiAnchor.UPPER_LEFT);
        this.actionName = ui.ellipsisButtonLabel(this.buttonDiploaction, "PW_DIPLOMACY_ACTION", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        ui.onClick(this.buttonDiploaction, () -> {
            if (this.enabled && this.onSelect != null) {
                this.onSelect.run();
            }
        });
        this.buttonDiploaction.addListener(new InputListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (pointer == -1 && DiploActionEntry.this.onHover != null) {
                    DiploActionEntry.this.onHover.run();
                }
            }
        });
    }

    public void setCallbacks(Runnable onSelect, Runnable onHover) {
        this.onSelect = onSelect;
        this.onHover = onHover;
    }

    public void setAction(CharSequence name, boolean enabled) {
        this.actionName.setText(name);
        this.enabled = enabled;
        this.buttonDiploaction.setDisabled(!enabled);
        this.buttonDiploaction.getColor().a = enabled ? 1f : DISABLED_ALPHA;
    }
}
