package com.populaire.projetguerrefroide.ui.view.war;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiWarSkin;
import com.populaire.projetguerrefroide.ui.widget.FlagImage;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class NavalLeftCombatSide extends UiWindow {
    private final Image terrainOverlay;
    private final Label shipsLabel;
    private final UiList<ShipOption> ships;
    private final FlagImage shield;
    private final Label leaderName;
    private final Label positioning;

    public NavalLeftCombatSide(UiBuilder ui) {
        super(ui, 256f, 320f);
        Skin warSkin = ui.skin(Skins.UI_WAR);
        Skin uiSkin = ui.skin(Skins.UI);
        this.terrainOverlay = ui.image(this, warSkin, UiWarSkin.Drawables.SURFACE_OVERLAY_NAVAL, 127f, -76f, UiAnchor.UPPER_LEFT);
        this.shipsLabel = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, 20f, 101f, 140f, 32f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.ships = ui.list(this, -11f, 219f, 206f, 357f, UiAnchor.UPPER_LEFT, 1f, 0f, 0f, builder -> new ShipOption(builder, true));
        this.shield = ui.flag(this, uiSkin, UiSkin.Drawables.FLAG_ALPHA, UiSkin.Drawables.FLAG_OVERLAY, 17f, -66f, UiAnchor.UPPER_LEFT);
        this.leaderName = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 16f, 15f, 110f, 16f, Align.top, UiAnchor.UPPER_LEFT);
        this.positioning = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 20f, 5f, 110f, 16f, Align.top, UiAnchor.UPPER_LEFT);
        this.leaderName.setEllipsis(true);
        this.positioning.setVisible(false);
    }

    public void setSide(TextureRegion flag, CharSequence country, CharSequence ships) {
        this.shield.setFlag(flag);
        this.leaderName.setText(country);
        this.shipsLabel.setText(ships);
    }

    public UiList<ShipOption> ships() {
        return this.ships;
    }
}
