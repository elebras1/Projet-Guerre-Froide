package com.populaire.projetguerrefroide.ui.view.production;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.populaire.projetguerrefroide.protocol.response.ProductionOverview;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProductionSkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class DeployUnitsCategories extends UiWindow {
    private final Button[] deployForces = new Button[ProductionOverview.FORCE_COUNT];

    public DeployUnitsCategories(UiBuilder ui, Runnable onChange) {
        super(ui, 400f, 41f);
        Button deployAll = this.category(ui, UiProductionSkin.Styles.Button.PROD_ICON_ALL_TGL, -62f, "DIP_ALL");
        this.deployForces[ProductionOverview.LAND] = this.category(ui, UiProductionSkin.Styles.Button.PROD_ICON_REST_TGL, 0f, "BUILD_DIVISION");
        this.deployForces[ProductionOverview.AIR] = this.category(ui, UiProductionSkin.Styles.Button.PROD_ICON_REST_TGL, 78f, "BUILD_AIR");
        this.deployForces[ProductionOverview.SEA] = this.category(ui, UiProductionSkin.Styles.Button.PROD_ICON_REST_TGL, 156f, "BUILD_SHIP");
        this.category(ui, UiProductionSkin.Styles.Button.PROD_ICON_REST_TGL, 234f, "").setVisible(false);
        ButtonGroup<Button> categories = new ButtonGroup<>(deployAll, this.deployForces[0], this.deployForces[1], this.deployForces[2]);
        categories.setMinCheckCount(1);
        categories.setMaxCheckCount(1);
        deployAll.setChecked(true);
        ui.onClick(deployAll, onChange);
        for (Button deployForce : this.deployForces) {
            ui.onClick(deployForce, onChange);
        }
    }

    boolean accepts(int force) {
        for (int other = 0; other < ProductionOverview.FORCE_COUNT; other++) {
            if (this.deployForces[other].isChecked()) {
                return other == force;
            }
        }
        return true;
    }

    private Button category(UiBuilder ui, String style, float x, String key) {
        Button button = ui.button(this, ui.skin(Skins.UI_PRODUCTION), style, x, -7f, UiAnchor.UPPER_LEFT);
        ui.ellipsisButtonLabel(button, key, FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        return button;
    }
}
