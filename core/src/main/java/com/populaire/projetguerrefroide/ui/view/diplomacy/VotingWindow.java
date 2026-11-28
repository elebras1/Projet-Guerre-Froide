package com.populaire.projetguerrefroide.ui.view.diplomacy;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class VotingWindow extends UiWindow {
    private final UiList<UiWindow> votingDescription;
    private final Label votingNoLabel;
    private final Label votingYesLabel;
    private final Label votingAbstainLabel;
    private final Label votingVetoLabel;

    public VotingWindow(UiBuilder ui) {
        super(ui, 500f, 300f);
        // bg_voting : GFX_diplomacy_bg_un_voting (votes de l'ONU absents de PGF (SPEC-009))
        // target_left : GFX_diplomacy_shield_left (votes de l'ONU absents de PGF (SPEC-009))
        // target_right : GFX_diplomacy_shield (votes de l'ONU absents de PGF (SPEC-009))
        this.votingDescription = ui.list(this, 25f, 76f, 288f, 170f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, UiWindow::new);
        // voting_no : GFX_diplomacy_un_yes_btn (votes de l'ONU absents de PGF (SPEC-009))
        this.votingNoLabel = ui.label(this, "VT_NO", FontsSkin.Styles.Label.JOCKEY_14_GLOW_RED, -100f, 256f, 280f, 32f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
        // voting_yes : GFX_diplomacy_un_no_btn (votes de l'ONU absents de PGF (SPEC-009))
        this.votingYesLabel = ui.label(this, "VT_YES", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 148f, 256f, 280f, 32f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
        // voting_abstain : GFX_diplomacy_un_abstain_btn (votes de l'ONU absents de PGF (SPEC-009))
        this.votingAbstainLabel = ui.label(this, "VT_ABSTAIN", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 63f, 256f, 280f, 32f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
        // voting_veto : GFX_diplomacy_un_veto_btn (votes de l'ONU absents de PGF (SPEC-009))
        this.votingVetoLabel = ui.label(this, "VT_VETO", FontsSkin.Styles.Label.JOCKEY_14_GLOW_RED, -22f, 256f, 280f, 32f, Align.top, UiAnchor.UPPER_LEFT, 4f, 0f);
    }
}
