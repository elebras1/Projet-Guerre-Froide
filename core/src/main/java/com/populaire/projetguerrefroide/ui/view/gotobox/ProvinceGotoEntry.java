package com.populaire.projetguerrefroide.ui.view.gotobox;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiGotoSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class ProvinceGotoEntry extends UiWindow {
    private final Button game;
    private final Label name;
    private Runnable onSelect;

    public ProvinceGotoEntry(UiBuilder ui) {
        super(ui, 265f, 32f);
        Skin gotoSkin = ui.skin(Skins.UI_GOTO);
        this.game = ui.button(this, gotoSkin, UiGotoSkin.Styles.Button.PROV_GOTO_BUTTON_TGL, -2f, -2f, UiAnchor.UPPER_LEFT);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 10f, 8f, 250f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        ui.onClick(this.game, () -> {
            if (ProvinceGotoEntry.this.onSelect != null) {
                ProvinceGotoEntry.this.onSelect.run();
            }
        });
    }

    public void setOnSelect(Runnable onSelect) {
        this.onSelect = onSelect;
    }

    public void setProvinceName(CharSequence name) {
        this.name.setText(name);
    }

    public void setSelected(boolean selected) {
        this.game.setChecked(selected);
    }
}
