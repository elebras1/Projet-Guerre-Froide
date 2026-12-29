package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.github.tommyettinger.ds.IntList;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.protocol.response.WarDetails;
import com.populaire.projetguerrefroide.protocol.response.WarRefusal;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.format.DateText;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiMainmenuIgSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProvinceSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.FlagImage;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class WarPanel extends UiWindow {
    private static final int WHITE_PEACE = 0;
    private static final int ARMISTICE = 1;
    private static final int GOAL = 2;
    private static final int TERM_COUNT = 3;
    private static final WarGoal[] GOALS = WarGoal.values();
    private static final WarRefusal[] REFUSALS = WarRefusal.values();
    private static final String[] TERM_KEYS = {"war_white_peace", "war_goal_armistice", "WAR_TERM_GOAL"};
    private final UiCatalog uiCatalog;
    private final TextFormat textFormat;
    private final DateText dateText;
    private final WarPanelListener listener;
    private final Label title;
    private final FlagImage leftShield;
    private final FlagImage rightShield;
    private final Label warscore;
    private final Button ownSide;
    private final Button enemySide;
    private final Button[] terms = new Button[TERM_COUNT];
    private final Label goal;
    private final UiList<WarPanelEntry> members;
    private final Label description;
    private final Label chance;
    private final Button agreeButton;
    private final Label agreeLabel;
    private final Label declineLabel;
    private final Label.LabelStyle winningStyle;
    private final Label.LabelStyle losingStyle;
    private final Label.LabelStyle acceptedStyle;
    private final Label.LabelStyle refusedStyle;
    private final IntList shown = new IntList();
    private final CharArray text = new CharArray(384);
    private final CharArray date = new CharArray(32);
    private WarDetails war;
    private long shownWar;
    private long shownOffer;
    private int selectedTerm;
    private boolean enemies;

    public WarPanel(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, DateText dateText, WarPanelListener listener) {
        super(ui, 436f, 564f);
        this.uiCatalog = uiCatalog;
        this.textFormat = textFormat;
        this.dateText = dateText;
        this.listener = listener;
        Skin warSkin = ui.skin(Skins.UI_WAR);
        Skin uiSkin = ui.skin(Skins.UI);
        Skin menuSkin = ui.skin(Skins.UI_MAINMENU_IG);
        ui.image(this, warSkin, UiWarSkin.Drawables.PEACE_BG, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.title = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_18_BLUE, 20f, 14f, 370f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.title.setEllipsis(true);
        ui.label(this, "war_score", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 137f, 54f, 166f, 16f, Align.top, UiAnchor.UPPER_LEFT);
        this.warscore = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_18_GREEN, 188f, 104f, 62f, 20f, Align.top, UiAnchor.UPPER_LEFT);
        this.leftShield = ui.flag(this, uiSkin, UiSkin.Drawables.FLAG_ALPHA, UiSkin.Drawables.FLAG_OVERLAY, 12f, 42f, UiAnchor.UPPER_LEFT);
        this.rightShield = ui.flag(this, uiSkin, UiSkin.Drawables.FLAG_ALPHA, UiSkin.Drawables.FLAG_OVERLAY, 315f, 42f, UiAnchor.UPPER_LEFT);
        this.ownSide = ui.button(this, warSkin, UiWarSkin.Styles.Button.PEACE_SIDE_TGL, 16f, 116f, UiAnchor.UPPER_LEFT);
        this.enemySide = ui.button(this, warSkin, UiWarSkin.Styles.Button.PEACE_SIDE_TGL, 321f, 116f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.ownSide, "WAR_SIDE_OURS", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        ui.buttonLabel(this.enemySide, "WAR_SIDE_ENEMIES", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        for (int term = 0; term < TERM_COUNT; term++) {
            int bound = term;
            this.terms[term] = ui.button(this, warSkin, UiWarSkin.Styles.Button.PEACE_TERM_TGL, 17f + 134f * term, 159f, UiAnchor.UPPER_LEFT);
            ui.ellipsisButtonLabel(this.terms[term], TERM_KEYS[term], FontsSkin.Styles.Label.ARIAL_11_BOLD_GLOW);
            ui.onClick(this.terms[term], () -> this.selectTerm(bound));
        }
        this.goal = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 22f, 184f, 394f, 16f, Align.top, UiAnchor.UPPER_LEFT);
        this.goal.setEllipsis(true);
        this.header(ui, warSkin, UiWarSkin.Styles.Button.PEACE_SORT_NAME_BTN, "WAR_COUNTRY", 16f);
        this.header(ui, warSkin, UiWarSkin.Styles.Button.PEACE_SORT_VALUE_BTN, "WAR_SUPPORT_SHORT", 194f);
        this.header(ui, warSkin, UiWarSkin.Styles.Button.PEACE_SORT_VALUE_BTN, "WAR_EXHAUSTION_SHORT", 270f);
        this.header(ui, warSkin, UiWarSkin.Styles.Button.PEACE_SORT_VALUE_BTN, "WAR_OCCUPIED_SHORT", 346f);
        this.members = ui.list(this, 18f, 242f, 381f, 152f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, rowUi -> new WarPanelEntry(rowUi, uiCatalog, textFormat, dateText, listener));
        this.description = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 18f, 404f, 254f, 104f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.description.setWrap(true);
        this.chance = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GREEN, 288f, 406f, 130f, 16f, Align.top, UiAnchor.UPPER_LEFT);
        this.agreeButton = ui.button(this, menuSkin, UiMainmenuIgSkin.Styles.Button.SETTINGS_OK_BTN, 220f, 516f, UiAnchor.UPPER_LEFT);
        this.agreeLabel = ui.buttonLabel(this.agreeButton, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE);
        Button declineButton = ui.button(this, menuSkin, UiMainmenuIgSkin.Styles.Button.SETTINGS_CANCEL_BTN, 67f, 516f, UiAnchor.UPPER_LEFT);
        this.declineLabel = ui.buttonLabel(declineButton, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_RED);
        Button closeButton = ui.button(this, ui.skin(Skins.UI_PROVINCE), UiProvinceSkin.Styles.Button.CLOSE_BTN_SMALL_BTN, 401f, 12f, UiAnchor.UPPER_LEFT);
        this.winningStyle = ui.font(FontsSkin.Styles.Label.JOCKEY_18_GREEN);
        this.losingStyle = ui.font(FontsSkin.Styles.Label.JOCKEY_18_RED);
        this.acceptedStyle = ui.font(FontsSkin.Styles.Label.JOCKEY_14_GREEN);
        this.refusedStyle = ui.font(FontsSkin.Styles.Label.JOCKEY_14_RED);
        Actor scoreArea = new Actor();
        scoreArea.setSize(66f, 66f);
        ui.add(this, scoreArea, 186f, 80f, UiAnchor.UPPER_LEFT);
        ui.tooltip(scoreArea, listener, this::describeScore);
        ui.onClick(this.ownSide, () -> this.showSide(false));
        ui.onClick(this.enemySide, () -> this.showSide(true));
        ui.onClick(this.agreeButton, this::agree);
        ui.onClick(declineButton, this::decline);
        ui.onClick(closeButton, listener::onCloseWarClicked);
        ui.shortcut(this, closeButton, Input.Keys.ESCAPE);
        ui.draggable(this);
    }

    public void setData(WarDetails war) {
        this.war = war;
        if (war.warId() != this.shownWar) {
            this.shownWar = war.warId();
            this.shownOffer = 0L;
            this.selectedTerm = WHITE_PEACE;
            this.enemies = false;
            this.refreshIdentity();
        }
        if (war.offerId() != this.shownOffer) {
            this.shownOffer = war.offerId();
            this.selectedTerm = war.offerId() == 0L ? this.selectedTerm : this.offeredTerm();
        }
        this.refreshScore();
        this.refreshMembers();
        this.refreshTerm();
    }

    private void refreshIdentity() {
        int own = this.war.memberCountry(this.war.leader(true));
        int enemy = this.war.memberCountry(this.war.leader(false));
        this.leftShield.setFlag(this.uiCatalog.flag(own));
        this.rightShield.setFlag(this.uiCatalog.flag(enemy));
        CharArray text = this.text;
        text.clear();
        if (this.war.nameId().isEmpty()) {
            text.append(this.uiCatalog.countryName(own)).append(" - ").append(this.uiCatalog.countryName(enemy));
        } else {
            text.append(this.ui.localise(this.war.nameId()));
        }
        this.title.setText(text);
        WarGoal warGoal = GOALS[this.war.goalType()];
        this.terms[GOAL].setVisible(warGoal != WarGoal.STATUS_QUO && warGoal != WarGoal.CIVIL_WAR);
        text.clear();
        text.append(this.uiCatalog.countryName(this.war.attacker() ? own : enemy)).append(" : ").append(this.ui.localise(goalKey(warGoal)));
        if (this.war.goalSubjectIndex() >= 0) {
            text.append(" (").append(this.uiCatalog.countryName(this.war.goalSubjectIndex())).append(')');
        }
        this.goal.setText(text);
    }

    private void refreshScore() {
        CharArray text = this.text;
        text.clear();
        this.warscore.setStyle(this.war.score() < 0f ? this.losingStyle : this.winningStyle);
        this.warscore.setText(this.signed(text, this.war.score(), 0));
    }

    private void refreshMembers() {
        this.setChecked(this.ownSide, !this.enemies);
        this.setChecked(this.enemySide, this.enemies);
        this.ownSide.setColor(this.enemies ? Color.GRAY : Color.WHITE);
        this.enemySide.setColor(this.enemies ? Color.WHITE : Color.GRAY);
        this.shown.clear();
        for (int member = 0; member < this.war.memberCount(); member++) {
            if (this.war.memberAlly(member) != this.enemies) {
                this.shown.add(member);
            }
        }
        this.members.setRowCount(this.shown.size());
        for (int row = 0; row < this.shown.size(); row++) {
            this.members.row(row).bind(this.war, this.shown.get(row));
        }
        this.members.layout();
    }

    private void refreshTerm() {
        for (int term = 0; term < TERM_COUNT; term++) {
            this.setChecked(this.terms[term], term == this.selectedTerm);
        }
        boolean offered = this.war.offerId() != 0L;
        boolean answering = offered && this.selectedTerm == this.offeredTerm();
        boolean conceding = this.selectedTerm == GOAL && !this.war.attacker();
        WarRefusal refusal = REFUSALS[this.war.termRefusal(this.term())];
        CharArray text = this.text;
        text.clear();
        if (answering) {
            text.append(this.uiCatalog.countryName(this.war.memberCountry(this.war.leader(false)))).append(' ').append(this.ui.localise("WAR_OFFERED_BY")).append('\n');
        }
        text.append(this.ui.localise(switch (this.selectedTerm) {
            case WHITE_PEACE -> "war_action_white_peace_desc";
            case ARMISTICE -> "war_action_armistice_desc";
            default -> conceding ? "WAR_CONCEDE_GOAL_DESC" : "war_action_demand_goal_desc";
        }));
        if (this.selectedTerm == GOAL && !conceding) {
            this.textFormat.appendFixed(text.append('\n').append(this.ui.localise("war_peace_cost")).append(" : "), this.war.cost(), 0);
        }
        if (refusal != WarRefusal.NONE && (!answering || refusal == WarRefusal.PEACE_PENDING)) {
            text.append('\n').append(this.ui.localise(refusalKey(refusal)));
        }
        this.description.setText(text);
        boolean signed = refusal == WarRefusal.PEACE_PENDING;
        boolean available = !signed && (answering || refusal == WarRefusal.NONE);
        this.chance.setStyle(available || signed ? this.acceptedStyle : this.refusedStyle);
        this.chance.setText(this.ui.localise(signed ? "peace_signed" : answering ? "WAR_PEACE_OFFERED" : available ? "WAR_PEACE_ACCEPTED" : "WAR_PEACE_REFUSED"));
        this.agreeButton.setTouchable(available ? Touchable.enabled : Touchable.disabled);
        this.agreeButton.setColor(1f, 1f, 1f, available ? 1f : 0.4f);
        this.agreeLabel.setText(this.ui.localise(answering ? "WAR_PEACE_ACCEPT" : "WAR_PEACE_PROPOSE"));
        this.declineLabel.setText(this.ui.localise(offered ? "WAR_PEACE_REFUSE" : "WAR_PEACE_CLOSE"));
    }

    private void selectTerm(int term) {
        this.selectedTerm = term;
        this.refreshTerm();
    }

    private void showSide(boolean enemies) {
        this.enemies = enemies;
        this.refreshMembers();
    }

    private void agree() {
        if (this.war.offerId() != 0L && this.selectedTerm == this.offeredTerm()) {
            this.listener.onAnswerPeaceClicked(this.war.offerId(), true);
        } else {
            this.listener.onOfferPeaceClicked(this.war.warId(), this.term());
        }
    }

    private void decline() {
        if (this.war.offerId() != 0L) {
            this.listener.onAnswerPeaceClicked(this.war.offerId(), false);
        } else {
            this.listener.onCloseWarClicked();
        }
    }

    private WarGoal term() {
        return switch (this.selectedTerm) {
            case WHITE_PEACE -> WarGoal.STATUS_QUO;
            case ARMISTICE -> WarGoal.ARMISTICE;
            default -> GOALS[this.war.goalType()];
        };
    }

    private int offeredTerm() {
        return switch (GOALS[this.war.offerTerm()]) {
            case STATUS_QUO -> WHITE_PEACE;
            case ARMISTICE -> ARMISTICE;
            case LIBERATE, PROTECTORATE, CEDE_CORES, CIVIL_WAR -> GOAL;
        };
    }

    private String describeScore() {
        CharArray out = new CharArray(192);
        this.signed(out.append(this.ui.localise("war_score")).append(" : "), this.war.score(), 1).append('\n');
        this.signed(out.append("- ").append(this.ui.localise("WAR_SCORE_OCCUPATION")).append(" : "), this.war.score() - this.war.battleScore(), 1).append('\n');
        this.signed(out.append("- ").append(this.ui.localise("war_battles")).append(" (").append(this.war.battles()).append(") : "), this.war.battleScore(), 1).append('\n');
        out.append(this.ui.localise("WAR_SINCE")).append(' ').append(this.dateText.format(this.date, this.war.startDay()));
        return out.toString();
    }

    private CharArray signed(CharArray out, float value, int decimals) {
        if (value > 0f) {
            out.append('+');
        }
        return this.textFormat.appendFixed(out, value, decimals);
    }

    private void setChecked(Button button, boolean checked) {
        button.setProgrammaticChangeEvents(false);
        button.setChecked(checked);
    }

    private void header(UiBuilder ui, Skin skin, String style, String key, float x) {
        Button plate = ui.button(this, skin, style, x, 205f, UiAnchor.UPPER_LEFT);
        plate.setTouchable(Touchable.disabled);
        ui.buttonLabel(plate, key, FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
    }

    private static String goalKey(WarGoal goal) {
        return switch (goal) {
            case STATUS_QUO -> "war_goal_status_quo";
            case LIBERATE -> "war_goal_liberate";
            case PROTECTORATE -> "war_goal_protectorate";
            case CEDE_CORES -> "war_goal_cede_cores";
            case CIVIL_WAR -> "war_goal_civil_war";
            case ARMISTICE -> "war_goal_armistice";
        };
    }

    private static String refusalKey(WarRefusal refusal) {
        return switch (refusal) {
            case NOT_LEADER -> "war_refusal_not_leader";
            case INSUFFICIENT_SCORE -> "war_refusal_insufficient_score";
            case PEACE_PENDING -> "war_refusal_peace_pending";
            case ENEMY_DETERMINED -> "war_refusal_enemy_determined";
            default -> "war_refusal_invalid_goal";
        };
    }
}
