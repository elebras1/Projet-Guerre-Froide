package com.populaire.projetguerrefroide.ui.view.nuclear;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiNuclearSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class NuclearTargetList extends UiWindow {
    private final Image background;
    private final Button btnClose;
    private final Label targetmode;
    private final Image provinceLabelIcon;
    private final Image ecoLabelIcon;
    private final Image milLabelIcon;
    private final Image platformLabelIcon;
    private final Button ledgerButton;
    private final UiList<TargetListEntry> targetListbox;
    private final UiList<TargetListEntry> missionListbox;
    private Runnable onClose;
    private Runnable onOpenLedger;

    public NuclearTargetList(UiBuilder ui) {
        super(ui, 380f, 376f);
        this.onClose = () -> {
        };
        this.onOpenLedger = () -> {
        };
        Skin nuclearSkin = ui.skin(Skins.UI_NUCLEAR);
        this.background = ui.image(this, nuclearSkin, UiNuclearSkin.Drawables.NUCLEAR_TARGETING, 0f, 0f, UiAnchor.UPPER_LEFT);
        this.btnClose = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.SMALL_CLOSE_BTN, 338f, 13f, UiAnchor.UPPER_LEFT);
        ui.onClick(this.btnClose, () -> this.onClose.run());
        this.targetmode = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 2f, 20f, 380f, 50f, Align.top, UiAnchor.UPPER_LEFT);
        this.provinceLabelIcon = ui.image(this, nuclearSkin, UiNuclearSkin.Drawables.VC_ICON_PROVINCES, 55f, 52f, UiAnchor.UPPER_LEFT);
        this.ecoLabelIcon = ui.image(this, nuclearSkin, UiNuclearSkin.Drawables.VC_ICON_ECONOMY_POINTS, 125f, 52f, UiAnchor.UPPER_LEFT);
        this.milLabelIcon = ui.image(this, nuclearSkin, UiNuclearSkin.Drawables.VC_ICON_ARMY_POINTS, 160f, 52f, UiAnchor.UPPER_LEFT);
        this.platformLabelIcon = ui.image(this, nuclearSkin, UiNuclearSkin.Drawables.PLATFORM_INFO, 250f, 52f, UiAnchor.UPPER_LEFT);
        this.ledgerButton = ui.button(this, nuclearSkin, UiNuclearSkin.Styles.Button.LEDGER_SHORTCUT_BTN, 310f, 54f, UiAnchor.UPPER_LEFT);
        ui.onClick(this.ledgerButton, () -> this.onOpenLedger.run());
        this.targetListbox = ui.list(this, 10f, 89f, 380f, 270f, UiAnchor.UPPER_LEFT, 1f, 1f, 1f, TargetListEntry::new);
        this.missionListbox = ui.list(this, 10f, 89f, 380f, 200f, UiAnchor.UPPER_LEFT, 1f, 1f, 1f, TargetListEntry::new);
    }

    public void onClose(Runnable onClose) {
        this.onClose = onClose;
    }

    public void onOpenLedger(Runnable onOpenLedger) {
        this.onOpenLedger = onOpenLedger;
    }
}
