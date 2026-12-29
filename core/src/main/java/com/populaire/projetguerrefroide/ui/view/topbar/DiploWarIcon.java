package com.populaire.projetguerrefroide.ui.view.topbar;

import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.response.CountryOverview;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.widget.FlagImage;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class DiploWarIcon extends UiWindow {
    private final UiCatalog uiCatalog;
    private final TextFormat textFormat;
    private final FlagImage flagIcon;
    private long warId;
    private int enemy;
    private float score;

    public DiploWarIcon(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, TopBarListener listener) {
        super(ui, 24f, 16f);
        this.uiCatalog = uiCatalog;
        this.textFormat = textFormat;
        Skin uiSkin = ui.skin(Skins.UI);
        this.flagIcon = ui.flag(this, uiSkin, UiSkin.Drawables.SMALL_FLAG_MASK, UiSkin.Drawables.SMALL_FLAG_OVERLAY, 0f, -1f, UiAnchor.UPPER_LEFT);
        ui.tooltip(this, listener, this::describe);
        ui.onClick(this, () -> listener.onWarClicked(this.warId));
    }

    void bind(CountryOverview country, int war) {
        this.warId = country.warId(war);
        this.enemy = country.warEnemy(war);
        this.score = country.warScore(war);
        this.flagIcon.setFlag(this.uiCatalog.flag(this.enemy));
    }

    private String describe() {
        CharArray out = new CharArray(96);
        out.append(this.ui.localise("WAR_AGAINST")).append(' ').append(this.uiCatalog.countryName(this.enemy)).append('\n').append(this.ui.localise("war_score")).append(" : ");
        return this.textFormat.appendFixed(this.score > 0f ? out.append('+') : out, this.score, 0).toString();
    }
}
