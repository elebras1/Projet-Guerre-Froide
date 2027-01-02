package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class CombatInfo extends UiWindow {
    private final Label attacker;
    private final Label title;
    private final Label defender;

    public CombatInfo(UiBuilder ui) {
        super(ui, 372f, 16f);
        this.attacker = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 6f, 2f, 80f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.title = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 40f, 2f, 292f, 14f, Align.top, UiAnchor.UPPER_LEFT);
        this.defender = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12_BOLD, 286f, 2f, 80f, 14f, Align.topRight, UiAnchor.UPPER_LEFT);
    }

    public void setInfo(CharSequence title, CharSequence attacker, CharSequence defender) {
        this.title.setText(title);
        this.attacker.setText(attacker);
        this.defender.setText(defender);
    }
}
