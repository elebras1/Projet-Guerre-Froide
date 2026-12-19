package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class OrderEntry extends UiWindow {
    private final Image checkboxBg;
    private final Button checkbox;
    private final Label name;
    private Runnable onSelect;

    public OrderEntry(UiBuilder ui) {
        super(ui, 250f, 32f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        Skin uiSkin = ui.skin(Skins.UI);
        this.checkboxBg = ui.image(this, warSkin, UiWarSkin.Drawables.ORDER_LAND_CHKBOX_BG, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.checkbox = ui.button(this, uiSkin, UiSkin.Styles.Button.CHECKBUTTON_TGL, 3f, 2f, UiAnchor.UPPER_LEFT);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 45f, 10f, 250f, 24f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.onSelect = () -> {
        };
        ui.onClick(this.checkbox, () -> this.onSelect.run());
    }

    public void setOrder(CharSequence name, boolean checked) {
        this.name.setText(name);
        this.checkbox.setProgrammaticChangeEvents(false);
        this.checkbox.setChecked(checked);
    }

    public void setOnSelect(Runnable onSelect) {
        this.onSelect = onSelect;
    }
}
