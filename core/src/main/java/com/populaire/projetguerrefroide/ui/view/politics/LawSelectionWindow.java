package com.populaire.projetguerrefroide.ui.view.politics;

import com.badlogic.gdx.scenes.scene2d.Touchable;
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
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class LawSelectionWindow extends UiWindow {
    private static final float WIDTH = 684f;
    private static final float HEIGHT = 420f;
    private final Image bg;
    private final Image trackCover;
    private final Label category;
    private final Label enactmentTime;
    private final UiList<PossibleLawEntry> lawList;
    private final Label status;
    private final Image backButton;
    private final Button cancel;
    private final Label cancel2Label;
    private final Label.LabelStyle statusStyle;
    private final Label.LabelStyle passedStyle;
    private final Label.LabelStyle failedStyle;

    public LawSelectionWindow(UiBuilder ui) {
        super(ui, WIDTH, HEIGHT);
        Skin politicsSkin = ui.skin(Skins.UI_POLITICS);
        this.bg = ui.ninePatch(this, politicsSkin, UiPoliticsSkin.Drawables.BG_NEWSELECTION, 0, 0, 80, 72, 0f, 0f, WIDTH, HEIGHT, UiAnchor.UPPER_LEFT);
        this.trackCover = ui.regionImage(this, politicsSkin, UiPoliticsSkin.Drawables.BG_NEWSELECTION, 600, 75, 15, 365, 576f, 72f, UiAnchor.UPPER_LEFT);
        this.trackCover.setSize(15f, HEIGHT - 72f - 72f + 4f);
        this.category = ui.label(this, "LAW_CATEGORY", FontsSkin.Styles.Label.JOCKEY_18_BLUE, 92f, 21f, 500f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.enactmentTime = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 92f, 58f, 500f, 14f, Align.top, UiAnchor.UPPER_LEFT);
        this.lawList = ui.list(this, 20f, 76f, 551f, 272f, UiAnchor.UPPER_LEFT, 6f, 0f, 0f, PossibleLawEntry::new);
        this.status = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 26f, 356f, 632f, 52f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.status.setWrap(true);
        this.statusStyle = ui.font(FontsSkin.Styles.Label.JOCKEY_14);
        this.passedStyle = ui.font(FontsSkin.Styles.Label.JOCKEY_14_GREEN);
        this.failedStyle = ui.font(FontsSkin.Styles.Label.JOCKEY_14_RED);
        this.backButton = ui.image(this, politicsSkin, UiPoliticsSkin.Drawables.POLITICS_BACKBTN, 54f, 515f, UiAnchor.UPPER_LEFT);
        this.cancel = ui.button(this, politicsSkin, UiPoliticsSkin.Styles.Button.POL_BIG_BTN, 122f, 521f, UiAnchor.UPPER_LEFT);
        this.cancel2Label = ui.label(this, "CANCEL", FontsSkin.Styles.Label.JOCKEY_16_DARK, 91f, 530f, 200f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.cancel2Label.setTouchable(Touchable.disabled);
        this.backButton.setVisible(false);
        this.cancel.setVisible(false);
        this.cancel2Label.setVisible(false);
    }

    public void setCategory(CharSequence category, CharSequence enactmentTime) {
        this.category.setText(category);
        this.enactmentTime.setText(enactmentTime);
    }

    public void setStatus(CharSequence status, int tone) {
        Label.LabelStyle style = tone > 0 ? this.passedStyle : tone < 0 ? this.failedStyle : this.statusStyle;
        if (this.status.getStyle() != style) {
            this.status.setStyle(style);
        }
        this.status.setText(status);
    }

    public UiList<PossibleLawEntry> lawList() {
        return this.lawList;
    }
}
