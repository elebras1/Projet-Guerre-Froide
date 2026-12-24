package com.populaire.projetguerrefroide.ui.view.economy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.badlogic.gdx.utils.Scaling;
import com.populaire.projetguerrefroide.protocol.response.BuildableBuildings;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.FontsSkin;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiEconomySkin;
import com.populaire.projetguerrefroide.ui.widget.LabelUtils;
import com.populaire.projetguerrefroide.ui.widget.UiAnchor;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;
import com.populaire.projetguerrefroide.ui.widget.UiWindow;

public class NewFactoryEntry extends UiWindow {
    private static final float BAR_X = 100f;
    private static final float BAR_Y = 2f;
    private static final float INPUT_X = 112f;
    private final Image newFactoryBg;
    private final Label workforceNumber;
    private final Label costNumber;
    private final Label dateNumber;
    private final NewFactoryResMember newFactoryResInputListbox;
    private final NewFactoryResMember newFactoryResOutputListbox;
    private final UiList<NewFactoryCostMember> factoryCostListbox;
    private final Image buildingImage;
    private final Image highlight;
    private final Label buildingName;
    private final UiCatalog uiCatalog;
    private final TextFormat textFormat;
    private final EconomyDrawables drawables;
    private final CharArray text;
    private int regionIndex;
    private int buildingType;
    private boolean allowed;
    private BuildableBuildings buildings;
    private int building;

    public NewFactoryEntry(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, EconomyDrawables drawables, EconomyPanelListener listener) {
        super(ui, 731f, 70f);
        this.uiCatalog = uiCatalog;
        this.textFormat = textFormat;
        this.drawables = drawables;
        this.text = new CharArray(16);
        this.buildingType = -1;
        Skin economySkin = ui.skin(Skins.UI_ECONOMY);
        this.newFactoryBg = ui.image(this, economySkin, UiEconomySkin.Drawables.FACTORY_BAR, BAR_X, BAR_Y, UiAnchor.UPPER_LEFT);
        this.workforceNumber = ui.label(this, "000", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 446f, 8f, 77f, 28f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.costNumber = ui.label(this, "000", FontsSkin.Styles.Label.JOCKEY_14_GREEN, 528f, 8f, 94f, 28f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.dateNumber = ui.label(this, "000", FontsSkin.Styles.Label.JOCKEY_14_GLOW_BLUE, 628f, 8f, 95f, 28f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.newFactoryResInputListbox = ui.add(this, new NewFactoryResMember(ui), INPUT_X, 19f, UiAnchor.UPPER_LEFT);
        this.newFactoryResOutputListbox = ui.add(this, new NewFactoryResMember(ui), 344f, 19f, UiAnchor.UPPER_LEFT);
        this.factoryCostListbox = ui.list(this, 426f, 2f, 129f, 33f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, NewFactoryCostMember::new);
        this.factoryCostListbox.setVisible(false);
        Image buildingImage = new Image(drawables.building(-1));
        buildingImage.setScaling(Scaling.fit);
        buildingImage.setSize(64f, 34f);
        this.buildingImage = ui.add(this, buildingImage, 35f, 13f, UiAnchor.UPPER_LEFT);
        this.buildingImage.setTouchable(Touchable.disabled);
        Image frame = new Image(economySkin, UiEconomySkin.Drawables.BUILDING_TEMPLATE);
        frame.setSize(68f, 36f);
        ui.add(this, frame, 33f, 12f, UiAnchor.UPPER_LEFT).setTouchable(Touchable.disabled);
        Image highlight = new Image(ui.context().getColorTexturePool().get(Color.rgba8888(0.4f, 0.8f, 1f, 0.16f)));
        highlight.setSize(631f, 62f);
        this.highlight = ui.add(this, highlight, BAR_X, BAR_Y, UiAnchor.UPPER_LEFT);
        this.highlight.setTouchable(Touchable.disabled);
        this.highlight.setVisible(false);
        this.buildingName = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14, INPUT_X, 49f, 328f, 16f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.setTouchable(Touchable.enabled);
        ui.tooltip(this, listener, this::describe);
        ui.onClick(this, () -> {
            if (this.allowed) {
                listener.onBuildBuildingClicked(this.regionIndex, this.buildingType);
            }
        });
        this.addListener(new InputListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                if (pointer == -1 && (fromActor == null || !fromActor.isDescendantOf(NewFactoryEntry.this))) {
                    NewFactoryEntry.this.setHovered(true);
                }
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                if (pointer == -1 && (toActor == null || !toActor.isDescendantOf(NewFactoryEntry.this))) {
                    NewFactoryEntry.this.setHovered(false);
                }
            }
        });
    }

    void bind(BuildableBuildings buildings, int building) {
        this.buildings = buildings;
        this.building = building;
        this.regionIndex = buildings.regionIndex();
        this.allowed = buildings.allowed();
        int type = buildings.buildingType(building);
        if (type != this.buildingType) {
            this.buildingType = type;
            this.buildingImage.setDrawable(this.drawables.building(type));
            this.buildingName.setText(this.uiCatalog.buildingTypeName(type));
            LabelUtils.truncateLabel(this.buildingName, 330f);
        }
        NewFactoryResMember inputs = this.newFactoryResInputListbox;
        int inputCount = Math.min(buildings.inputCount(building), NewFactoryResMember.SLOTS);
        for (int slot = 0; slot < NewFactoryResMember.SLOTS; slot++) {
            if (slot < inputCount) {
                inputs.setSlot(slot, this.drawables.lightGreen(), this.drawables.good(buildings.inputGood(building, slot)));
            } else {
                inputs.hideSlot(slot);
            }
        }
        NewFactoryResMember output = this.newFactoryResOutputListbox;
        output.setSlot(0, this.drawables.lightBlue(), this.drawables.good(buildings.outputGood(building)));
        for (int slot = 1; slot < NewFactoryResMember.SLOTS; slot++) {
            output.hideSlot(slot);
        }
        this.text.clear();
        this.workforceNumber.setText(this.textFormat.compact(this.text, buildings.workforce(building)));
        this.costNumber.setText(this.textFormat.compact(this.text, Math.round(buildings.cost(building))));
        this.text.clear();
        this.dateNumber.setText(this.text.append(buildings.days(building)));
        this.setColor(1f, 1f, 1f, this.allowed ? 1f : 0.5f);
    }

    private String describe() {
        CharArray out = new CharArray(192);
        out.append(this.uiCatalog.buildingTypeName(this.buildingType));
        out.append('\n').append(this.ui.localise("INPUT")).append(" : ");
        for (int slot = 0; slot < this.buildings.inputCount(this.building); slot++) {
            if (slot > 0) {
                out.append(", ");
            }
            out.append(this.uiCatalog.goodName(this.buildings.inputGood(this.building, slot)));
        }
        out.append('\n').append(this.ui.localise("OUTPUT")).append(" : ").append(this.uiCatalog.goodName(this.buildings.outputGood(this.building)));
        out.append('\n').append(this.ui.localise("ECO_WORKERS")).append(" : ").append(this.buildings.workforce(this.building));
        out.append('\n').append(this.ui.localise("CONSTRUCTION_COST")).append(" : ").append(Math.round(this.buildings.cost(this.building)));
        out.append('\n').append(this.ui.localise("CONSTRUCTION_TIME")).append(" : ").append(this.buildings.days(this.building)).append(' ').append(this.ui.localise("ECO_DAYS"));
        return out.toString();
    }

    private void setHovered(boolean hovered) {
        this.highlight.setVisible(hovered && this.allowed);
    }
}
