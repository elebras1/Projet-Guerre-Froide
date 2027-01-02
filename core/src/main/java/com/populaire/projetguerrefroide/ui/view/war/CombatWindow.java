package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProvinceSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.OverlappingBox;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class CombatWindow extends UiWindow {
    private static final float TERRAIN_SCALE = 0.5f;
    private final Image combatBg;
    private final Image combatNavalBg;
    private final Image combatTerrain;
    private final Label combatWidth;
    private final OverlappingBox combatModifiers;
    private final UiList<CombatInfo> combatinfo;
    private final Label shipsRange;
    private final Button closebutton;
    private final Button retreatButton;
    private final Image combatProgressBack;
    private final Image combatProgress;
    private final Image combatBarOverlay;
    private final Label labelBattlename;
    private final LandLeftCombatSide leftSide;
    private final LandRightCombatSide rightSide;
    private final NavalLeftCombatSide navalLeftSide;
    private final NavalRightCombatSide navalRightSide;
    private final float progressWidth;
    private Runnable onClose;

    public CombatWindow(UiBuilder ui) {
        super(ui, 600f, 800f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        Skin provinceSkin = ui.skin(Skins.UI_PROVINCE);
        this.combatBg = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_BG, -1f, 93f, UiAnchor.UPPER_LEFT);
        this.combatNavalBg = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_NAVAL_BG, -1f, 93f, UiAnchor.UPPER_LEFT);
        this.combatTerrain = ui.image(this, provinceSkin, UiProvinceSkin.Drawables.PROV_TERRAIN_PLAINS, 130f, 155f, UiAnchor.UPPER_LEFT);
        this.combatWidth = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_18_BLUE, 100f, 318f, 232f, 32f, Align.top, UiAnchor.UPPER_LEFT, 4f, 4f);
        this.combatModifiers = ui.overlappingBox(this, 15f, 259f, 400f, 32f, 1f, false, UiAnchor.UPPER_LEFT);
        this.combatinfo = ui.list(this, 16f, 332f, 388f, 71f, UiAnchor.UPPER_LEFT, 1f, 0f, 0f, CombatInfo::new);
        this.shipsRange = ui.label(this, "", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK, 200f, 301f, 40f, 14f, Align.top, UiAnchor.UPPER_LEFT);
        this.closebutton = ui.button(this, warSkin, UiWarSkin.Styles.Button.AIRCOMBAT_CLOSE_BTN, 401f, -696f, UiAnchor.LOWER_LEFT);
        ui.shortcut(this, this.closebutton, Input.Keys.ESCAPE);
        this.retreatButton = ui.button(this, warSkin, UiWarSkin.Styles.Button.COMBAT_RETREAT_BTN, 12f, -695f, UiAnchor.LOWER_LEFT);
        ui.shortcut(this, this.retreatButton, Input.Keys.R);
        this.combatProgressBack = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_PROGRESS, 20f, 236f, UiAnchor.UPPER_LEFT);
        this.combatProgress = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_PROGRESS, 20f, 236f, UiAnchor.UPPER_LEFT);
        this.combatBarOverlay = ui.image(this, warSkin, UiWarSkin.Drawables.COMBAT_GREEN_BAR_OVERLAY, 15f, 230f, UiAnchor.UPPER_LEFT);
        this.labelBattlename = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_18_BLUE, 30f, 108f, 365f, 24f, Align.top, UiAnchor.UPPER_LEFT);
        this.leftSide = ui.add(this, new LandLeftCombatSide(ui), 0f, 201f, UiAnchor.UPPER_LEFT);
        this.rightSide = ui.add(this, new LandRightCombatSide(ui), 211f, 201f, UiAnchor.UPPER_LEFT);
        this.navalLeftSide = ui.add(this, new NavalLeftCombatSide(ui), 0f, 201f, UiAnchor.UPPER_LEFT);
        this.navalRightSide = ui.add(this, new NavalRightCombatSide(ui), 211f, 201f, UiAnchor.UPPER_LEFT);
        this.progressWidth = this.combatProgress.getWidth();
        this.combatProgressBack.setColor(Color.RED);
        this.combatTerrain.setSize(this.combatTerrain.getWidth() * TERRAIN_SCALE, this.combatTerrain.getHeight() * TERRAIN_SCALE);
        this.retreatButton.setVisible(false);
        this.combatModifiers.setVisible(false);
        this.onClose = () -> {
        };
        ui.onClick(this.closebutton, () -> this.onClose.run());
    }

    public void setBattle(CharSequence title, CharSequence length, Drawable terrain, float attackerShare, boolean naval) {
        this.combatBg.setVisible(!naval);
        this.combatWidth.setVisible(!naval);
        this.leftSide.setVisible(!naval);
        this.rightSide.setVisible(!naval);
        this.combatNavalBg.setVisible(naval);
        this.shipsRange.setVisible(naval);
        this.combatinfo.setVisible(naval);
        this.navalLeftSide.setVisible(naval);
        this.navalRightSide.setVisible(naval);
        this.labelBattlename.setText(title);
        this.combatWidth.setText(length);
        this.shipsRange.setText(length);
        if (this.combatTerrain.getDrawable() != terrain) {
            this.combatTerrain.setDrawable(terrain);
            this.combatTerrain.setSize(terrain.getMinWidth() * TERRAIN_SCALE, terrain.getMinHeight() * TERRAIN_SCALE);
            this.layout();
        }
        this.combatProgress.setWidth(this.progressWidth * Math.clamp(attackerShare, 0f, 1f));
    }

    public LandLeftCombatSide attacker() {
        return this.leftSide;
    }

    public LandRightCombatSide defender() {
        return this.rightSide;
    }

    public UiList<CombatInfo> infos() {
        return this.combatinfo;
    }

    public NavalLeftCombatSide navalAttacker() {
        return this.navalLeftSide;
    }

    public NavalRightCombatSide navalDefender() {
        return this.navalRightSide;
    }

    public void onClose(Runnable onClose) {
        this.onClose = onClose;
    }
}
