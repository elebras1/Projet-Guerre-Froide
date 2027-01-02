package com.populaire.projetguerrefroide.screen.presenter;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.CharArray;
import com.populaire.projetguerrefroide.protocol.catalog.Catalog;
import com.populaire.projetguerrefroide.protocol.request.RequestKind;
import com.populaire.projetguerrefroide.protocol.response.BattleDetails;
import com.populaire.projetguerrefroide.screen.GameSession;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.UiContext;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.request.RequestWatch;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.UiProvinceSkin;
import com.populaire.projetguerrefroide.ui.view.war.CombatInfo;
import com.populaire.projetguerrefroide.ui.view.war.CombatWindow;
import com.populaire.projetguerrefroide.ui.view.war.DivisionOption;
import com.populaire.projetguerrefroide.ui.view.war.ShipOption;
import com.populaire.projetguerrefroide.ui.view.war.WarDrawables;
import com.populaire.projetguerrefroide.ui.widget.SkinDrawables;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;
import com.populaire.projetguerrefroide.ui.widget.UiList;

public class CombatPresenter extends RequestingPresenter {
    private static final float WINDOW_WIDTH = 444f;
    private static final float WINDOW_HEIGHT = 800f;
    private static final float BACKGROUND_CENTRE_FROM_BOTTOM = 359f;
    private final UiContext uiContext;
    private final TextFormat textFormat;
    private final CharArray title = new CharArray(64);
    private final CharArray first = new CharArray(48);
    private final CharArray second = new CharArray(48);
    private final CharArray third = new CharArray(48);
    private CombatWindow window;
    private RequestWatch<BattleDetails> battleWatch;
    private WarDrawables drawables;
    private Drawable[] terrainDrawables;
    private Drawable oceanDrawable;
    private int provinceIndex = -1;
    private boolean opening;

    public CombatPresenter(GameSession session, UiContext uiContext, TextFormat textFormat) {
        super(session);
        this.uiContext = uiContext;
        this.textFormat = textFormat;
    }

    @Override
    public void initialize(Stage stage) {
        UiBuilder ui = new UiBuilder(this.uiContext);
        this.window = new CombatWindow(ui);
        this.window.setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        this.window.setPosition((stage.getWidth() - WINDOW_WIDTH) / 2f, stage.getHeight() / 2f - BACKGROUND_CENTRE_FROM_BOTTOM);
        this.window.setVisible(false);
        this.window.onClose(this::close);
        ui.draggable(this.window);
        stage.addActor(this.window);
        Catalog catalog = this.session.uiCatalog().catalog();
        Skin provinceSkin = ui.skin(Skins.UI_PROVINCE);
        this.drawables = new WarDrawables(ui);
        this.oceanDrawable = provinceSkin.getDrawable(UiProvinceSkin.Drawables.PROV_TERRAIN_OCEAN);
        Drawable plains = provinceSkin.getDrawable(UiProvinceSkin.Drawables.PROV_TERRAIN_PLAINS);
        this.terrainDrawables = new Drawable[catalog.terrains().size()];
        for (int i = 0; i < this.terrainDrawables.length; i++) {
            this.terrainDrawables[i] = SkinDrawables.optional(provinceSkin, "prov_terrain_" + catalog.terrains().nameId(i), plains);
        }
        this.battleWatch = this.watch(RequestKind.BATTLE_DETAILS, new BattleDetails(), new BattleDetails(),
            () -> this.provinceIndex >= 0 && (this.opening || this.window.isVisible()),
            params -> params.index(this.provinceIndex), RequestWatch.Staleness.EVERY_REVISION, this::applyBattle);
    }

    public void open(int provinceIndex) {
        this.provinceIndex = provinceIndex;
        this.opening = true;
        this.battleWatch.invalidate();
    }

    public void close() {
        this.window.setVisible(false);
        this.provinceIndex = -1;
        this.opening = false;
    }

    private void applyBattle(BattleDetails battle) {
        if (!battle.found()) {
            this.close();
            return;
        }
        UiCatalog catalog = this.session.uiCatalog();
        CharArray title = this.title;
        title.clear();
        boolean naval = catalog.catalog().provinces().isSea(battle.provinceIndex());
        title.append(this.localise(naval ? "WAR_BATTLE_SEA" : "WAR_BATTLE_OF")).append(' ').append(catalog.provinceName(battle.provinceIndex()));
        CharArray length = this.first;
        length.clear();
        length.append(this.localise("WAR_BATTLE_DAY")).append(' ').append(battle.days());
        float attacker = battle.strength(BattleDetails.ATTACKER);
        float defender = battle.strength(BattleDetails.DEFENDER);
        float total = attacker + defender;
        Drawable terrain = naval ? this.oceanDrawable : this.terrainDrawables[catalog.catalog().provinces().terrainIndex(battle.provinceIndex())];
        this.window.setBattle(title, length, terrain, total <= 0f ? 0.5f : attacker / total, naval);
        if (naval) {
            this.fillInfos(battle);
            this.fillShips(battle, BattleDetails.ATTACKER);
            this.fillShips(battle, BattleDetails.DEFENDER);
        } else {
            this.fillSide(battle, BattleDetails.ATTACKER);
            this.fillSide(battle, BattleDetails.DEFENDER);
        }
        if (this.opening) {
            this.window.setVisible(true);
            this.window.toFront();
            this.opening = false;
        }
    }

    private void fillInfos(BattleDetails battle) {
        UiList<CombatInfo> infos = this.window.infos();
        infos.setRowCount(battle.surprise() ? 4 : 3);
        CharArray attacker = this.first;
        CharArray defender = this.second;
        attacker.clear();
        defender.clear();
        this.textFormat.appendFixed(attacker, battle.strength(BattleDetails.ATTACKER), 1);
        this.textFormat.appendFixed(defender, battle.strength(BattleDetails.DEFENDER), 1);
        infos.row(0).setInfo(this.localise("WAR_BATTLE_FORCE"), attacker, defender);
        attacker.clear();
        defender.clear();
        this.textFormat.appendFixed(attacker, battle.losses(BattleDetails.ATTACKER), 1);
        this.textFormat.appendFixed(defender, battle.losses(BattleDetails.DEFENDER), 1);
        infos.row(1).setInfo(this.localise("WAR_BATTLE_LOSSES"), attacker, defender);
        attacker.clear();
        defender.clear();
        attacker.append(battle.dice(BattleDetails.ATTACKER));
        defender.append(battle.dice(BattleDetails.DEFENDER));
        infos.row(2).setInfo(this.localise("WAR_BATTLE_DICE"), attacker, defender);
        if (battle.surprise()) {
            infos.row(3).setInfo(this.localise("WAR_BATTLE_SURPRISE"), "", "");
        }
        infos.layout();
    }

    private void fillShips(BattleDetails battle, int side) {
        UiCatalog catalog = this.session.uiCatalog();
        int countryIndex = battle.country(side);
        CharArray count = this.first;
        count.clear();
        count.append(battle.unitCount(side)).append(' ').append(this.localise("WAR_SHIPS"));
        if (battle.reserve(side) > 0) {
            count.append(" (+").append(battle.reserve(side)).append(')');
        }
        UiList<ShipOption> ships;
        if (side == BattleDetails.ATTACKER) {
            this.window.navalAttacker().setSide(catalog.flag(countryIndex), catalog.countryName(countryIndex), count);
            ships = this.window.navalAttacker().ships();
        } else {
            this.window.navalDefender().setSide(catalog.flag(countryIndex), catalog.countryName(countryIndex), count);
            ships = this.window.navalDefender().ships();
        }
        ships.setRowCount(battle.unitCount(side));
        for (int unit = 0; unit < battle.unitCount(side); unit++) {
            ships.row(unit).setShip(this.drawables.hull(battle.unitType(side, unit)), this.localise(battle.unitName(side, unit)), battle.unitStrength(side, unit), battle.unitOrganisation(side, unit));
        }
        ships.layout();
    }

    private void fillSide(BattleDetails battle, int side) {
        UiCatalog catalog = this.session.uiCatalog();
        int countryIndex = battle.country(side);
        CharArray dice = this.first;
        CharArray engaged = this.second;
        CharArray reserves = this.third;
        dice.clear();
        engaged.clear();
        reserves.clear();
        dice.append(battle.dice(side));
        engaged.append(this.localise("WAR_BATTLE_ENGAGED")).append(' ').append(battle.unitCount(side));
        reserves.append(this.localise("WAR_BATTLE_RESERVE")).append(' ').append(battle.reserve(side));
        UiList<DivisionOption> committed;
        UiList<DivisionOption> secondLine;
        if (side == BattleDetails.ATTACKER) {
            this.window.attacker().setSide(catalog.flag(countryIndex), catalog.countryName(countryIndex), dice, engaged, reserves);
            committed = this.window.attacker().committed();
            secondLine = this.window.attacker().reserves();
        } else {
            this.window.defender().setSide(catalog.flag(countryIndex), catalog.countryName(countryIndex), dice, engaged, reserves);
            committed = this.window.defender().committed();
            secondLine = this.window.defender().reserves();
        }
        int frontCount = 0;
        int backCount = 0;
        for (int unit = 0; unit < battle.unitCount(side); unit++) {
            if (battle.unitBack(side, unit)) {
                backCount++;
            } else {
                frontCount++;
            }
        }
        committed.setRowCount(frontCount);
        secondLine.setRowCount(backCount);
        int frontRow = 0;
        int backRow = 0;
        for (int unit = 0; unit < battle.unitCount(side); unit++) {
            DivisionOption row = battle.unitBack(side, unit) ? secondLine.row(backRow++) : committed.row(frontRow++);
            String formation = battle.unitFormation(side, unit);
            row.setUnit(this.localise(battle.unitType(side, unit)), this.localise(formation), battle.unitStrength(side, unit), battle.unitOrganisation(side, unit));
        }
        committed.layout();
        secondLine.layout();
    }

    private String localise(String key) {
        return this.uiContext.getLocalisation().getOrDefault(key, key);
    }

    @Override
    public void dispose() {
    }
}
