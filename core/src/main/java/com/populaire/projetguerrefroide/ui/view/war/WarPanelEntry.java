package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.response.WarDetails;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.format.DateText;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.FlagImage;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class WarPanelEntry extends UiWindow {
    private final UiCatalog uiCatalog;
    private final TextFormat textFormat;
    private final DateText dateText;
    private final FlagImage flag;
    private final Label country;
    private final Label support;
    private final Label exhaustion;
    private final Label occupation;
    private final Label.LabelStyle goodStyle;
    private final Label.LabelStyle badStyle;
    private final CharArray text = new CharArray(32);
    private WarDetails war;
    private int member;
    private int shownCountry = -1;

    public WarPanelEntry(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, DateText dateText, WarPanelListener listener) {
        super(ui, 384f, 37f);
        this.uiCatalog = uiCatalog;
        this.textFormat = textFormat;
        this.dateText = dateText;
        Skin uiSkin = ui.skin(Skins.UI);
        ui.image(this, ui.skin(Skins.UI_WAR), UiWarSkin.Drawables.PEACE_PLATE, -1f, -3f, UiAnchor.UPPER_LEFT);
        this.flag = ui.flag(this, uiSkin, UiSkin.Drawables.SMALL_FLAG_MASK, UiSkin.Drawables.SMALL_FLAG_OVERLAY, 7f, 10f, UiAnchor.UPPER_LEFT);
        this.country = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 52f, 12f, 124f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.country.setEllipsis(true);
        this.support = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GREEN, 181f, 12f, 72f, 16f, Align.top, UiAnchor.UPPER_LEFT);
        this.exhaustion = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 257f, 12f, 72f, 16f, Align.top, UiAnchor.UPPER_LEFT);
        this.occupation = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 332f, 12f, 48f, 16f, Align.top, UiAnchor.UPPER_LEFT);
        this.goodStyle = ui.font(FontsSkin.Styles.Label.JOCKEY_14_GREEN);
        this.badStyle = ui.font(FontsSkin.Styles.Label.JOCKEY_14_RED);
        ui.tooltip(this, listener, this::describe);
    }

    void bind(WarDetails war, int member) {
        this.war = war;
        this.member = member;
        int countryIndex = war.memberCountry(member);
        if (countryIndex != this.shownCountry) {
            this.shownCountry = countryIndex;
            this.flag.setFlag(this.uiCatalog.flag(countryIndex));
            this.country.setText(this.uiCatalog.countryName(countryIndex));
        }
        this.support.setStyle(war.memberSupport(member) < 0f ? this.badStyle : this.goodStyle);
        this.support.setText(this.textFormat.fixed(this.text, war.memberSupport(member), 1));
        this.exhaustion.setText(this.textFormat.fixed(this.text, war.memberExhaustion(member), 1));
        this.occupation.setText(this.textFormat.fixed(this.text, war.memberOccupation(member), 0).append('%'));
    }

    private String describe() {
        WarDetails war = this.war;
        int member = this.member;
        CharArray out = new CharArray(320);
        out.append(this.uiCatalog.countryName(war.memberCountry(member))).append('\n');
        float weekly = war.weeklyLoss() + war.memberOccupationLoss(member) + war.memberCasualtyLoss(member) + war.memberExhaustionLoss(member);
        this.textFormat.appendFixed(out.append(this.ui.localise("WAR_SUPPORT")).append(" : "), war.memberSupport(member), 1).append('\n');
        this.loss(out.append(this.ui.localise("WAR_SUPPORT_WEEKLY")).append(" : "), weekly).append('\n');
        this.loss(out.append("- ").append(this.ui.localise("WAR_SUPPORT_TIME")).append(" : "), war.weeklyLoss()).append('\n');
        this.textFormat.appendFixed(out.append("- ").append(this.ui.localise("WAR_SUPPORT_OCCUPATION")).append(" ("), war.memberOccupation(member), 1).append("%) : ");
        this.loss(out, war.memberOccupationLoss(member)).append('\n');
        this.textFormat.appendFixed(out.append("- ").append(this.ui.localise("WAR_SUPPORT_LOSSES")).append(" ("), war.memberLosses(member), 2).append("%) : ");
        this.loss(out, war.memberCasualtyLoss(member)).append('\n');
        this.textFormat.appendFixed(out.append("- ").append(this.ui.localise("WAR_EXHAUSTION")).append(" ("), war.memberExhaustion(member), 1).append(") : ");
        this.loss(out, war.memberExhaustionLoss(member));
        if (war.memberCapitalLost(member)) {
            this.loss(out.append('\n').append(this.ui.localise("WAR_SUPPORT_CAPITAL")).append(" : "), war.capitalLoss());
        }
        if (war.memberCapitulationDay(member) != WarDetails.NO_CAPITULATION) {
            out.append('\n').append(this.ui.localise("WAR_CAPITULATION_DATE")).append(' ').append(this.dateText.format(this.text, war.memberCapitulationDay(member)));
        }
        return out.toString();
    }

    private CharArray loss(CharArray out, float loss) {
        return this.textFormat.appendFixed(out, -loss, 2);
    }
}
