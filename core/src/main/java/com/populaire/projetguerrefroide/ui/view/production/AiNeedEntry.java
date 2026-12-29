package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProductionSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class AiNeedEntry extends UiWindow {
    private final Label name;
    private final Label needs;
    private final ProductionText text;
    private int force = -1;

    public AiNeedEntry(UiBuilder ui, ProductionText text, ProductionListener listener) {
        super(ui, 576f, 52f);
        this.text = text;
        Skin productionSkin = ui.skin(Skins.UI_PRODUCTION);
        ui.image(this, productionSkin, UiProductionSkin.Drawables.PROD_THEATER_PLATE, 5f, -2f, UiAnchor.UPPER_LEFT);
        this.name = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 10f, 9f, 160f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.needs = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 190f, 20f, 325f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT, 4f, 0f);
        this.needs.setEllipsis(true);
        Button build = ui.button(this, productionSkin, UiProductionSkin.Styles.Button.PROD_THEATER_BUILD_BTN, 524f, 12f, UiAnchor.UPPER_LEFT);
        ui.onClick(build, () -> listener.onBuildForceClicked(this.force));
    }

    void bind(ProductionOverview production, int force) {
        if (this.force != force) {
            this.force = force;
            this.name.setText(this.ui.localise(ConvoyEntry.FORCE_KEYS[force]));
        }
        this.needs.setText(this.text.deployment(production, force));
    }
}
