package com.populaire.projetguerrefroide.ui.view.gotobox;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiGotoSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiMainmenuIgSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class GotoWindow extends UiWindow {
    private final Image gotoBox;
    private final UiList<ProvinceGotoEntry> provinces;
    private final Button gotoActor;
    private final Label gotoBtnLabel;
    private final Button cancel;
    private final Label cancelBtnLabel;
    private final Label gotoText;
    private final TextField gotoEdit;
    private int selectedRow;
    private Runnable onClose;
    private Runnable onSearch;
    private Runnable onGoto;

    public GotoWindow(UiBuilder ui) {
        super(ui, 312f, 412f);
        this.selectedRow = -1;
        this.onClose = () -> {
        };
        this.onSearch = () -> {
        };
        this.onGoto = () -> {
        };
        Skin gotoSkin = ui.skin(Skins.UI_GOTO);
        Skin ingameSkin = ui.skin(Skins.UI_MAINMENU_IG);
        this.gotoBox = ui.image(this, gotoSkin, UiGotoSkin.Drawables.BG_FIND_PROVINCE, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.provinces = ui.list(this, 17f, 109f, 287f, 259f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, ProvinceGotoEntry::new);
        this.gotoActor = ui.button(this, ingameSkin, UiMainmenuIgSkin.Styles.Button.SETTINGS_OK_BTN, 174f, 389f, UiAnchor.UPPER_LEFT);
        this.gotoBtnLabel = ui.label(this, "GOTO_GOTO", FontsSkin.Styles.Label.JOCKEY_16_GLOW_BLUE, 164f, 398f, 161f, 24f, Align.top, UiAnchor.UPPER_LEFT);
        this.cancel = ui.button(this, ingameSkin, UiMainmenuIgSkin.Styles.Button.SETTINGS_CANCEL_BTN, 21f, 389f, UiAnchor.UPPER_LEFT);
        this.cancelBtnLabel = ui.label(this, "GOTO_CANCEL", FontsSkin.Styles.Label.JOCKEY_16_GLOW_RED, 11f, 398f, 161f, 24f, Align.top, UiAnchor.UPPER_LEFT);
        this.gotoText = ui.label(this, "GOTO_LIST_BOX", FontsSkin.Styles.Label.JOCKEY_24, 73f, 20f, 190f, 18f, Align.top, UiAnchor.UPPER_LEFT);
        this.gotoEdit = ui.textField(this, null, null, "", FontsSkin.Styles.Label.JOCKEY_14, 25f, 69f, 280f, 20f, UiAnchor.UPPER_LEFT, 0f, 0f);
        ui.onChange(this.gotoEdit, () -> this.onSearch.run());
        ui.onClick(this.gotoActor, () -> this.onGoto.run());
        ui.onClick(this.cancel, () -> this.onClose.run());
    }

    public void onClose(Runnable onClose) {
        this.onClose = onClose;
    }

    public void onSearch(Runnable onSearch) {
        this.onSearch = onSearch;
    }

    public void onGoto(Runnable onGoto) {
        this.onGoto = onGoto;
    }

    public void focusEdit() {
        if (this.getStage() != null) {
            this.getStage().setKeyboardFocus(this.gotoEdit);
        }
    }

    public void unfocusEdit() {
        if (this.getStage() != null) {
            this.getStage().setKeyboardFocus(null);
        }
    }

    public UiList<ProvinceGotoEntry> provinces() {
        return this.provinces;
    }

    public String searchText() {
        return this.gotoEdit.getText();
    }

    public void select(int row) {
        this.selectedRow = row;
        for (int i = 0; i < this.provinces.getRowCount(); i++) {
            this.provinces.row(i).setSelected(i == row);
        }
    }

    public int selectedRow() {
        return this.selectedRow;
    }

    public void clearSelection() {
        this.selectedRow = -1;
        for (int i = 0; i < this.provinces.getRowCount(); i++) {
            this.provinces.row(i).setSelected(false);
        }
    }
}
