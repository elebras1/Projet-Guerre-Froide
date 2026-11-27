package com.populaire.projetguerrefroide.ui.view.politics;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiPoliticsSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class CurrentLawEntry extends UiWindow {
    private Runnable onSelect;
    private final Image highlight;
    private final Label category;
    private final Button selectButton;
    private final Label which;
    private final Button.ButtonStyle normalStyle;
    private final Button.ButtonStyle selectedStyle;

    public CurrentLawEntry(UiBuilder ui) {
        super(ui, 293f, 16f);
        Skin politicsSkin = ui.skin(Skins.UI_POLITICS);
        this.highlight = ui.add(this, new Image(ui.context().getColorTexturePool().get(Color.rgba8888(0.62f, 0.12f, 0.08f, 0.35f))), 0f, 0f, UiAnchor.UPPER_LEFT);
        this.highlight.setSize(293f, 16f);
        this.category = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 5f, 1f, 117f, 16f, Align.left, UiAnchor.UPPER_LEFT);
        this.category.setEllipsis(true);
        this.selectButton = ui.button(this, politicsSkin, UiPoliticsSkin.Styles.Button.LAW_BUTTON_BTN, 122f, 0f, UiAnchor.UPPER_LEFT);
        this.which = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 126f, 1f, 163f, 16f, Align.center, UiAnchor.UPPER_LEFT);
        this.which.setEllipsis(true);
        this.normalStyle = this.selectButton.getStyle();
        this.selectedStyle = new Button.ButtonStyle(this.normalStyle);
        this.selectedStyle.up = this.normalStyle.down;
        this.selectedStyle.over = this.normalStyle.down;
        ui.onClick(this.selectButton, () -> this.onSelect.run());
    }

    public void setOnSelect(Runnable onSelect) {
        this.onSelect = onSelect;
    }

    public void setLaw(CharSequence category, CharSequence law, boolean selected) {
        this.category.setText(category);
        this.which.setText(law);
        this.highlight.setVisible(selected);
        Button.ButtonStyle style = selected ? this.selectedStyle : this.normalStyle;
        if (this.selectButton.getStyle() != style) {
            this.selectButton.setStyle(style);
        }
    }
}
