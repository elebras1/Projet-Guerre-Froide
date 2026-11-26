package com.populaire.projetguerrefroide.ui.view.economy;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.badlogic.gdx.utils.Scaling;
import com.populaire.projetguerrefroide.protocol.response.BuildableBuildings;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiEconomySkin;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class NewFactoryEntry extends UiWindow {
    private final Image newFactoryBg;
    private final Label workforceNumber;
    private final Label costNumber;
    private final Label dateNumber;
    private final UiList<NewFactoryResMember> newFactoryResInputListbox;
    private final UiList<NewFactoryResMember> newFactoryResOutputListbox;
    private final UiList<NewFactoryCostMember> factoryCostListbox;
    private final Image buildingImage;
    private final UiCatalog uiCatalog;
    private final TextFormat textFormat;
    private final EconomyDrawables drawables;
    private final CharArray text;
    private int regionIndex;
    private int buildingType;
    private boolean allowed;

    public NewFactoryEntry(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, EconomyDrawables drawables, EconomyPanelListener listener) {
        super(ui, 719f, 62f);
        this.uiCatalog = uiCatalog;
        this.textFormat = textFormat;
        this.drawables = drawables;
        this.text = new CharArray(16);
        this.buildingType = -1;
        Skin economySkin = ui.skin(Skins.UI_ECONOMY);
        this.newFactoryBg = ui.image(this, economySkin, UiEconomySkin.Drawables.BUILDINGS_BG, 33f, -3f, UiAnchor.UPPER_LEFT);
        this.workforceNumber = ui.label(this, "000", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 446f, 5f, 60f, 28f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.costNumber = ui.label(this, "000", FontsSkin.Styles.Label.JOCKEY_14_GREEN, 545f, 5f, 40f, 28f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.dateNumber = ui.label(this, "000", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 622f, 5f, 90f, 28f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.newFactoryResInputListbox = ui.list(this, 108f, 14f, 129f, 68f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, NewFactoryResMember::new);
        this.newFactoryResOutputListbox = ui.list(this, 276f, 14f, 129f, 68f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, NewFactoryResMember::new);
        this.factoryCostListbox = ui.list(this, 426f, 2f, 129f, 33f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, NewFactoryCostMember::new);
        this.newFactoryBg.setVisible(false);
        this.factoryCostListbox.setVisible(false);
        this.newFactoryResInputListbox.setRowCount(1);
        this.newFactoryResOutputListbox.setRowCount(1);
        Image buildingImage = new Image(drawables.building(-1));
        buildingImage.setScaling(Scaling.fit);
        buildingImage.setSize(64f, 34f);
        this.buildingImage = ui.add(this, buildingImage, 40f, 14f, UiAnchor.UPPER_LEFT);
        this.buildingImage.setTouchable(Touchable.disabled);
        this.setTouchable(Touchable.enabled);
        ui.onClick(this, () -> {
            if (this.allowed) {
                listener.onBuildBuildingClicked(this.regionIndex, this.buildingType);
            }
        });
        this.addListener(new InputListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (pointer == -1 && (fromActor == null || !fromActor.isDescendantOf(NewFactoryEntry.this))) {
                    listener.updateHoverTooltip(uiCatalog.buildingTypeName(NewFactoryEntry.this.buildingType));
                }
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (pointer == -1 && (toActor == null || !toActor.isDescendantOf(NewFactoryEntry.this))) {
                    listener.hideUiTooltip();
                }
            }
        });
    }

    int buildingType() {
        return this.buildingType;
    }

    void bind(BuildableBuildings buildings, int building) {
        this.regionIndex = buildings.regionIndex();
        this.allowed = buildings.allowed();
        int type = buildings.buildingType(building);
        if (type != this.buildingType) {
            this.buildingType = type;
            this.buildingImage.setDrawable(this.drawables.building(type));
        }
        NewFactoryResMember inputs = this.newFactoryResInputListbox.row(0);
        int inputCount = Math.min(buildings.inputCount(building), NewFactoryResMember.SLOTS);
        for (int slot = 0; slot < NewFactoryResMember.SLOTS; slot++) {
            if (slot < inputCount) {
                inputs.setSlot(slot, this.drawables.lightGreen(), this.drawables.good(buildings.inputGood(building, slot)));
            } else {
                inputs.hideSlot(slot);
            }
        }
        NewFactoryResMember output = this.newFactoryResOutputListbox.row(0);
        output.setSlot(0, this.drawables.lightBlue(), this.drawables.good(buildings.outputGood(building)));
        for (int slot = 1; slot < NewFactoryResMember.SLOTS; slot++) {
            output.hideSlot(slot);
        }
        this.text.clear();
        this.workforceNumber.setText(this.text.append(buildings.workforce(building)));
        this.costNumber.setText(this.textFormat.compact(this.text, Math.round(buildings.cost(building))));
        this.text.clear();
        this.dateNumber.setText(this.text.append(buildings.days(building)));
        this.setColor(1f, 1f, 1f, this.allowed ? 1f : 0.5f);
    }
}
