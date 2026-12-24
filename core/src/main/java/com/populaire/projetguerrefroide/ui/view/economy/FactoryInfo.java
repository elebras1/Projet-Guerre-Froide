package com.populaire.projetguerrefroide.ui.view.economy;

import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.response.BuildingDetails;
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

public class FactoryInfo extends UiWindow {
    private static final float FULL_SUPPLY = 0.995f;
    private static final float DISABLED_ALPHA = 0.45f;
    private final Image factoryImage;
    private final Label factoryName;
    private final Label regionName;
    private final Label workforce;
    private final Label input;
    private final Label output;
    private final UiList<FactoryResMember> factoryResInputListbox;
    private final UiList<FactoryResMember> factoryResOutputListbox;
    private final Image efficiencyIcon;
    private final Label efficiencyNumber;
    private final Image productivityIcon;
    private final Label productivityNumber;
    private final Label machines;
    private final Label limit;
    private final Image workforceIcon;
    private final UiList<FactoryWorkforceMember> factoryWrkfrcLvlListbox;
    private final Label potentialLabel;
    private final Label equipmentLabel;
    private final Label production;
    private final Label result;
    private final Label privateOwner;
    private final Button expandButton;
    private final Button suspendButton;
    private final Button demolishButton;
    private final Label suspendLabel;
    private final Label demolishLabel;
    private final UiCatalog uiCatalog;
    private final EconomyDrawables drawables;
    private final CharArray text;
    private final CharArray number;
    private final TextFormat textFormat;
    private final String machinesPrefix;
    private final String limitPrefix;
    private long buildingId;
    private boolean suspended;
    private boolean confirmingDemolish;
    private boolean stateControlled = true;
    private boolean expandable = true;
    private BuildingDetails details;

    public FactoryInfo(UiBuilder ui, UiCatalog uiCatalog, TextFormat textFormat, EconomyDrawables drawables, EconomyPanelListener listener) {
        super(ui, 500f, 130f);
        this.uiCatalog = uiCatalog;
        this.drawables = drawables;
        this.textFormat = textFormat;
        this.number = new CharArray(32);
        this.text = new CharArray(128);
        this.machinesPrefix = ui.localise("INDUSTRY_MACHINES");
        this.limitPrefix = ui.localise("INDUSTRY_LIMIT");
        Skin economySkin = ui.skin(Skins.UI_ECONOMY);
        this.factoryImage = ui.image(this, economySkin, UiEconomySkin.Drawables.PINNED_STEEL_FACTORY, -111f, 208f, UiAnchor.UPPER_LEFT);
        this.factoryName = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_16_PAPER, 380f, 198f, 210f, 28f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.regionName = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_16_PAPER, 410f, 218f, 150f, 28f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.workforce = ui.label(this, "", FontsSkin.Styles.Label.ARIAL12, 950f, 265f, 120f, 28f, Align.topLeft, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.input = ui.label(this, "INPUT", FontsSkin.Styles.Label.JOCKEY_16_PAPER, 205f, 198f, 90f, 28f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.output = ui.label(this, "OUTPUT", FontsSkin.Styles.Label.JOCKEY_16_PAPER, 205f, 274f, 90f, 28f, Align.top, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.factoryResInputListbox = ui.list(this, 100f, 228f, 260f, 100f, UiAnchor.UPPER_LEFT, 15f, 0f, 0f, FactoryResMember::new);
        this.factoryResOutputListbox = ui.list(this, 100f, 299f, 260f, 70f, UiAnchor.UPPER_LEFT, 15f, 0f, 0f, FactoryResMember::new);
        this.efficiencyIcon = ui.image(this, economySkin, UiEconomySkin.Drawables.ECO_ICON_INDUSTRY, 380f, 247f, UiAnchor.UPPER_LEFT);
        this.efficiencyNumber = ui.label(this, "", FontsSkin.Styles.Label.DANGER_14, 360f, 252f, 120f, 28f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.productivityIcon = ui.image(this, economySkin, UiEconomySkin.Drawables.PROD_ICON, 380f, 279f, UiAnchor.UPPER_LEFT);
        this.productivityNumber = ui.label(this, "", FontsSkin.Styles.Label.DANGER_14, 360f, 283f, 120f, 28f, Align.topRight, UiAnchor.UPPER_LEFT, 0f, 4f);
        this.production = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 194f, 291f, 175f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.result = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 194f, 304f, 175f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.machines = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 194f, 317f, 175f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.limit = ui.label(this, "", FontsSkin.Styles.Label.JOCKEY_14_DARK, 194f, 330f, 175f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.potentialLabel = ui.label(this, "SHEET_POTENTIAL", FontsSkin.Styles.Label.JOCKEY_14_DARK, 404f, 255f, 55f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.equipmentLabel = ui.label(this, "SHEET_EQUIPMENT", FontsSkin.Styles.Label.JOCKEY_14_DARK, 404f, 286f, 55f, 14f, Align.topLeft, UiAnchor.UPPER_LEFT);
        this.privateOwner = ui.label(this, "SHEET_PRIVATE", FontsSkin.Styles.Label.JOCKEY_14_DARK, 489f, 296f, 108f, 14f, Align.top, UiAnchor.UPPER_LEFT);
        this.workforceIcon = ui.image(this, economySkin, UiEconomySkin.Drawables.ECO_ICON_WORKERS_2, 375f, 313f, UiAnchor.UPPER_LEFT);
        this.factoryWrkfrcLvlListbox = ui.list(this, 360f, 320f, 118f, 18f, UiAnchor.UPPER_LEFT, 0f, 0f, 0f, FactoryWorkforceMember::new);
        this.expandButton = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_FOLDER_YELLOW_BTN, 497f, 247f, UiAnchor.UPPER_LEFT);
        ui.buttonLabel(this.expandButton, "EXPAND", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.suspendButton = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_FOLDER_YELLOW_BTN, 497f, 271f, UiAnchor.UPPER_LEFT);
        this.suspendLabel = ui.buttonLabel(this.suspendButton, "SUSPEND", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        this.demolishButton = ui.button(this, economySkin, UiEconomySkin.Styles.Button.ECO_FOLDER_RED_BTN, 497f, 319f, UiAnchor.UPPER_LEFT);
        this.demolishLabel = ui.buttonLabel(this.demolishButton, "DEMOLISH", FontsSkin.Styles.Label.ARIAL_11_BOLD_BLACK);
        // paper_clip_icon : GFX_tech_folder_paper_clip (sans asset PGF)
        this.workforce.setVisible(false);
        this.factoryResInputListbox.setRowCount(1);
        this.factoryResOutputListbox.setRowCount(1);
        this.factoryWrkfrcLvlListbox.setRowCount(1);
        this.privateOwner.setVisible(false);
        this.factoryResInputListbox.row(0).explain(listener, this::describeInput);
        this.factoryResOutputListbox.row(0).explain(listener, this::describeOutput);
        this.explain(listener, this.potentialLabel, "TIP_POTENTIAL");
        this.explain(listener, this.efficiencyNumber, "TIP_POTENTIAL");
        this.explain(listener, this.equipmentLabel, "TIP_EQUIPMENT");
        this.explain(listener, this.productivityNumber, "TIP_EQUIPMENT");
        ui.tooltip(this.workforceIcon, listener, this::describeWorkforce);
        ui.tooltip(this.factoryWrkfrcLvlListbox, listener, this::describeWorkforce);
        this.explain(listener, this.production, "TIP_OUTPUT");
        this.explain(listener, this.result, "TIP_PROFIT");
        this.explain(listener, this.machines, "TIP_EQUIPMENT");
        this.explain(listener, this.limit, "TIP_LIMIT");
        ui.tooltip(this.expandButton, listener, () -> this.describeAction(this.stateControlled && !this.expandable ? "TIP_MAX_LEVEL" : "TIP_EXPAND"));
        ui.tooltip(this.suspendButton, listener, () -> this.describeAction(this.suspended ? "TIP_RESUME" : "TIP_SUSPEND"));
        ui.tooltip(this.demolishButton, listener, () -> this.describeAction("TIP_DEMOLISH"));
        ui.onClick(this.expandButton, () -> {
            if (!this.expandButton.isDisabled()) {
                listener.onExpandBuildingClicked(this.buildingId);
            }
        });
        ui.onClick(this.suspendButton, () -> {
            if (this.suspendButton.isDisabled()) {
                return;
            }
            if (this.suspended) {
                listener.onResumeBuildingClicked(this.buildingId);
            } else {
                listener.onSuspendBuildingClicked(this.buildingId);
            }
        });
        ui.onClick(this.demolishButton, () -> {
            if (this.demolishButton.isDisabled()) {
                return;
            }
            if (this.confirmingDemolish) {
                this.setConfirmingDemolish(false);
                listener.onDemolishBuildingClicked(this.buildingId);
            } else {
                this.setConfirmingDemolish(true);
            }
        });
    }

    long buildingId() {
        return this.buildingId;
    }

    void bind(BuildingDetails building) {
        if (this.buildingId != building.buildingId()) {
            this.setConfirmingDemolish(false);
        }
        this.details = building;
        this.buildingId = building.buildingId();
        if (this.suspended != building.suspended()) {
            this.suspended = building.suspended();
            this.suspendLabel.setText(this.ui.localise(this.suspended ? "RESUME" : "SUSPEND"));
        }
        boolean enabled = building.stateControlled();
        this.stateControlled = enabled;
        this.expandable = building.level() + building.levelsQueued() < building.maxLevel();
        this.privateOwner.setVisible(!enabled);
        this.setActionEnabled(this.expandButton, enabled && this.expandable);
        this.setActionEnabled(this.suspendButton, enabled);
        this.setActionEnabled(this.demolishButton, enabled);
        int type = building.buildingTypeIndex();
        this.factoryName.setText(this.uiCatalog.buildingTypeName(type));
        this.text.clear();
        this.text.append(this.uiCatalog.regionName(building.regionIndex())).append(" - ").append(building.level()).append('/').append(building.maxLevel());
        if (building.levelsQueued() > 0) {
            this.text.append(" (+").append(building.levelsQueued()).append(')');
        }
        this.regionName.setText(this.text);
        Drawable pinned = this.drawables.pinned(type);
        this.factoryImage.setVisible(pinned != null);
        if (pinned != null && this.factoryImage.getDrawable() != pinned) {
            this.factoryImage.setDrawable(pinned);
        }
        FactoryResMember inputs = this.factoryResInputListbox.row(0);
        for (int slot = 0; slot < FactoryResMember.SLOTS; slot++) {
            if (slot < building.inputGoodCount()) {
                float supply = building.inputSupply(slot);
                boolean shortage = supply >= 0f && supply < FULL_SUPPLY;
                inputs.setSlot(slot, shortage ? this.drawables.metalGrey() : this.drawables.metalGreen(), this.drawables.good(building.inputGood(slot)));
                this.text.clear();
                if (shortage) {
                    this.text.append((int) (supply * 100f)).append('%');
                }
                inputs.setSupply(slot, this.text);
            } else {
                inputs.hideSlot(slot);
            }
        }
        FactoryResMember output = this.factoryResOutputListbox.row(0);
        output.setSlot(0, this.drawables.metalBlue(), this.drawables.good(building.outputGoodIndex()));
        for (int slot = 1; slot < FactoryResMember.SLOTS; slot++) {
            output.hideSlot(slot);
        }
        this.factoryWrkfrcLvlListbox.row(0).setLevel(building.workers(), building.maxWorkers());
        this.textFormat.fixed(this.number, building.production(), 1);
        this.text.clear();
        this.production.setText(this.text.append(this.number).append(' ').append(this.ui.localise("ECO_PER_DAY")));
        this.textFormat.compact(this.number, Math.round(building.profit()));
        this.text.clear();
        this.result.setText(this.text.append(this.ui.localise(building.owner().key())).append(", ").append(this.ui.localise("ECO_PROFIT")).append(' ').append(this.number).append(' ').append(this.ui.localise("ECO_PER_DAY")));
        LabelUtils.truncateLabel(this.result, 175f);
        this.setPercent(this.efficiencyNumber, building.potentialShare());
        this.setPercent(this.productivityNumber, building.equipmentShare());
        this.text.clear();
        this.machines.setText(this.text.append(this.machinesPrefix).append(' ').append(building.machineYear()));
        this.text.clear();
        this.limit.setText(this.text.append(this.limitPrefix).append(' ').append(this.ui.localise(building.limit().key())));
    }

    private void setPercent(Label label, float share) {
        this.text.clear();
        label.setText(this.text.append(Math.round(share * 100f)).append('%'));
    }

    private void setActionEnabled(Button button, boolean enabled) {
        button.setDisabled(!enabled);
        button.setColor(1f, 1f, 1f, enabled ? 1f : DISABLED_ALPHA);
    }

    private void setConfirmingDemolish(boolean confirming) {
        this.confirmingDemolish = confirming;
        this.demolishLabel.setText(this.ui.localise(confirming ? "CONFIRM_DEMOLISH" : "DEMOLISH"));
    }

    private void explain(EconomyPanelListener listener, Label label, String key) {
        this.ui.tooltip(label, listener, () -> this.ui.localise(key));
    }

    private String describeWorkforce() {
        return this.ui.localise("TIP_REGION_WORKERS_BUILDING") + " : " + this.details.workers() + " / " + this.details.maxWorkers();
    }

    private String describeAction(String key) {
        return this.ui.localise(this.stateControlled ? key : "TIP_PRIVATE");
    }

    private String describeInput(int slot) {
        String name = this.uiCatalog.goodName(this.details.inputGood(slot));
        float supply = this.details.inputSupply(slot);
        return supply < 0f ? name : name + "\n" + this.ui.localise("TIP_SUPPLIED") + " : " + (int) (supply * 100f) + "%";
    }

    private String describeOutput(int slot) {
        return this.uiCatalog.goodName(this.details.outputGoodIndex());
    }
}
