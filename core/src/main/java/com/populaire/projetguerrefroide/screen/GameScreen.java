package com.populaire.projetguerrefroide.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.github.tommyettinger.ds.ObjectList;
import com.monstrous.gdx.webgpu.graphics.utils.WgScreenUtils;
import com.populaire.projetguerrefroide.adapter.graphics.WgCustomStage;
import com.populaire.projetguerrefroide.adapter.graphics.WgProjection;
import com.populaire.projetguerrefroide.adapter.graphics.WgScreenViewport;
import com.populaire.projetguerrefroide.protocol.catalog.ProvinceTable;
import com.populaire.projetguerrefroide.protocol.request.MapMode;
import com.populaire.projetguerrefroide.screen.input.GameInputHandler;
import com.populaire.projetguerrefroide.screen.presenter.*;
import com.populaire.projetguerrefroide.ui.UiResources;
import com.populaire.projetguerrefroide.ui.UiContext;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
import com.populaire.projetguerrefroide.ui.skin.SkinNames.Skins;
import com.populaire.projetguerrefroide.ui.view.menubar.InGameMenu;
import com.populaire.projetguerrefroide.screen.input.GameInputListener;

import java.util.List;

import static com.populaire.projetguerrefroide.ProjetGuerreFroide.WORLD_HEIGHT;
import static com.populaire.projetguerrefroide.ProjetGuerreFroide.WORLD_WIDTH;

public class GameScreen implements Screen, GameInputListener, GameFlowHandler {
    private final ScreenManager screenManager;
    private final UiContext uiContext;
    private final GameSession session;
    private final UiResources uiResources;
    private final OrthographicCamera cam;
    private final WgProjection projection;
    private final InputMultiplexer multiplexer;
    private final GameInputHandler inputHandler;
    private final MainMenuInGamePresenter mainMenuInGamePresenter;
    private final TopBarPresenter topBarPresenter;
    private final ProvincePanelPresenter provincePanelPresenter;
    private final TooltipPresenter tooltipPresenter;
    private final EconomyPanelPresenter economyPanelPresenter;
    private final ProductionPresenter productionPresenter;
    private final CountryRankingPresenter countryRankingPresenter;
    private final PoliticsPanelPresenter politicsPanelPresenter;
    private final DiplomacyPanelPresenter diplomacyPanelPresenter;
    private final EventWindowPresenter eventWindowPresenter;
    private final MenuMapPresenter menuMapPresenter;
    private final WarPresenter warPresenter;
    private final AllyCallPresenter allyCallPresenter;
    private final CombatPresenter combatPresenter;
    private final MilitaryPresenter militaryPresenter;
    private final MapForcesPresenter mapForcesPresenter;
    private final List<Presenter> presenters;
    private final Stage stage;
    private float time;
    private boolean paused;

    public GameScreen(ScreenManager screenManager, UiContext uiContext, GameSession session, UiResources uiResources) {
        this.screenManager = screenManager;
        this.uiContext = uiContext;
        this.session = session;
        this.uiResources = uiResources;
        this.cam = new OrthographicCamera(WORLD_WIDTH, WORLD_HEIGHT);
        this.projection = new WgProjection();
        int capital = session.mapView().capitalOf(session.uiState().playerCountry());
        if (capital >= 0) {
            ProvinceTable provinces = session.uiCatalog().catalog().provinces();
            this.cam.position.set(provinces.positionX(capital), provinces.positionY(capital), 0);
        }
        this.cam.update();
        this.multiplexer = new InputMultiplexer();
        this.inputHandler = new GameInputHandler(this.cam, this);
        this.uiResources.loadGameLocalisation(this.uiContext, session.uiCatalog().catalog().events().themes());
        this.presenters = new ObjectList<>();

        AssetManager assetManager = uiContext.getAssetManager();
        Skin skinUi = assetManager.get(Skins.UI);
        Skin skinFlags = assetManager.get(Skins.FLAGS);
        this.stage = new WgCustomStage(new WgScreenViewport(), skinUi, skinFlags);
        TextFormat textFormat = new TextFormat(uiContext.getLocalisation());

        this.mainMenuInGamePresenter = new MainMenuInGamePresenter(uiContext, uiResources, this, screenManager, session.uiCatalog(), session.uiState()::playerCountry);
        this.topBarPresenter = new TopBarPresenter(session, this.uiContext, this, textFormat);
        this.provincePanelPresenter = new ProvincePanelPresenter(session, this.uiContext, this, textFormat);
        this.tooltipPresenter = new TooltipPresenter(session, this.uiContext, skinUi, skinFlags);
        this.economyPanelPresenter = new EconomyPanelPresenter(session, this.uiContext, this, textFormat);
        this.productionPresenter = new ProductionPresenter(session, this.uiContext, this, textFormat);
        this.countryRankingPresenter = new CountryRankingPresenter(session, this.uiContext, textFormat);
        this.politicsPanelPresenter = new PoliticsPanelPresenter(session, this.uiContext, textFormat);
        this.diplomacyPanelPresenter = new DiplomacyPanelPresenter(session, this.uiContext, this, textFormat);
        this.eventWindowPresenter = new EventWindowPresenter(session, this.uiContext);
        this.menuMapPresenter = new MenuMapPresenter(session, this.uiContext, this);
        this.warPresenter = new WarPresenter(session, this.uiContext, this, textFormat);
        this.allyCallPresenter = new AllyCallPresenter(session, this.uiContext);
        this.combatPresenter = new CombatPresenter(session, this.uiContext, textFormat);
        this.militaryPresenter = new MilitaryPresenter(session, this.uiContext, this, this.combatPresenter, this.provincePanelPresenter, textFormat);
        this.mapForcesPresenter = new MapForcesPresenter(session, this.uiContext, this);
        this.initializeDebug();

        this.mainMenuInGamePresenter.initialize(this.stage);
        this.topBarPresenter.initialize(this.stage);
        this.provincePanelPresenter.initialize(this.stage);
        this.tooltipPresenter.initialize(this.stage);
        this.economyPanelPresenter.initialize(this.stage);
        this.productionPresenter.initialize(this.stage);
        this.politicsPanelPresenter.initialize(this.stage);
        this.diplomacyPanelPresenter.initialize(this.stage);
        this.menuMapPresenter.initialize(this.stage);
        this.countryRankingPresenter.initialize(this.stage);
        this.eventWindowPresenter.initialize(this.stage);
        this.warPresenter.initialize(this.stage);
        this.allyCallPresenter.initialize(this.stage);
        this.militaryPresenter.initialize(this.stage);
        this.combatPresenter.initialize(this.stage);
        this.mapForcesPresenter.initialize(this.stage);
        this.presenters.add(this.topBarPresenter);
        this.presenters.add(this.provincePanelPresenter);
        this.presenters.add(this.tooltipPresenter);
        this.presenters.add(this.economyPanelPresenter);
        this.presenters.add(this.productionPresenter);
        this.presenters.add(this.politicsPanelPresenter);
        this.presenters.add(this.diplomacyPanelPresenter);
        this.presenters.add(this.menuMapPresenter);
        this.presenters.add(this.countryRankingPresenter);
        this.presenters.add(this.eventWindowPresenter);
        this.presenters.add(this.warPresenter);
        this.presenters.add(this.allyCallPresenter);
        this.presenters.add(this.militaryPresenter);
        this.presenters.add(this.combatPresenter);
        this.presenters.add(this.mapForcesPresenter);
        this.multiplexer.addProcessor(this.stage);
        this.multiplexer.addProcessor(this.inputHandler);
        Gdx.input.setInputProcessor(this.multiplexer);
        this.paused = false;
    }

    private void initializeDebug() {
        if(this.uiContext.getSettings().isDebugMode()) {
            DebugPresenter debugPresenter = new DebugPresenter(uiContext, this.session);
            debugPresenter.initialize(this.stage);
            this.presenters.add(debugPresenter);
        }
    }

    @Override
    public void onClick(int x, int y) {
        if (this.isMouseOverWindow()) {
            return;
        }
        int provinceIndex = this.session.mapView().provinceIndexAt(x, y);
        this.uiContext.getAudioContext().playClick();
        this.session.uiState().selectProvince(provinceIndex);
        this.session.uiState().clearFormations();
        this.session.mapView().highlightProvince(provinceIndex);
        boolean battleOpened = this.militaryPresenter.openBattleAt(provinceIndex, this.session.mapView().seaZoneAt(x, y));
        int ownerIndex = this.session.mapView().ownerOf(provinceIndex);
        if (!battleOpened && ownerIndex >= 0 && ownerIndex != this.session.uiState().playerCountry()) {
            this.provincePanelPresenter.close();
            this.openDiplomacyPanel(ownerIndex);
        } else {
            this.provincePanelPresenter.open(provinceIndex);
        }
    }

    @Override
    public void onRightClick(int x, int y) {
        if (this.isMouseOverWindow() || !this.militaryPresenter.hasSelection()) {
            return;
        }
        int provinceIndex = this.session.mapView().provinceIndexAt(x, y);
        this.uiContext.getAudioContext().playClick();
        this.militaryPresenter.moveSelection(provinceIndex, this.session.mapView().seaZoneAt(x, y));
    }

    @Override
    public void onHover(int x, int y) {
        int provinceIndex = this.session.mapView().provinceIndexAt(x, y);
        Actor actor = this.mouseActor();
        boolean overCounter = actor != null && this.mapForcesPresenter.contains(actor);
        int seaZone = this.session.mapView().seaZoneAt(x, y);
        if (actor == null || overCounter) {
            this.militaryPresenter.hoverTarget(provinceIndex, seaZone);
        } else {
            this.militaryPresenter.hoverTarget(-1, -1);
        }
        if (provinceIndex >= 0 && actor == null) {
            this.tooltipPresenter.updateMapTooltip(provinceIndex);
        } else if (seaZone >= 0 && actor == null && (this.session.uiState().mapMode() == MapMode.NAVAL || this.militaryPresenter.hasFleetSelected())) {
            this.tooltipPresenter.updateSeaTooltip(this.militaryPresenter.describeSea(seaZone));
        } else {
            this.tooltipPresenter.hideMapTooltip();
        }
    }

    @Override
    public void onEscape() {
        if (!this.paused) {
            this.pause();
            this.mainMenuInGamePresenter.show();
        } else {
            this.mainMenuInGamePresenter.close();
        }
    }

    @Override
    public void openInGameMenu() {
        this.pause();
        this.mainMenuInGamePresenter.show();
    }

    @Override
    public boolean isPaused() {
        return this.paused;
    }

    private boolean isMouseOverWindow() {
        Actor actor = this.mouseActor();
        return actor != null && !this.mapForcesPresenter.contains(actor);
    }

    private Actor mouseActor() {
        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();
        return this.stage.hit(mouseX, mouseY, true);
    }

    @Override
    public void showTooltip(String content) {
        this.tooltipPresenter.updateUiTooltip(content);
    }

    @Override
    public void hideTooltip() {
        this.tooltipPresenter.hideUiTooltip();
    }

    @Override
    public void moveCameraTo(int x, int y) {
        this.inputHandler.moveCamera(x, y);
    }

    @Override
    public void zoomIn() {
        this.inputHandler.zoomIn();
    }

    @Override
    public void zoomOut() {
        this.inputHandler.zoomOut();
    }

    @Override
    public void show() {
        this.uiContext.getCursorManager().defaultCursor();
        this.uiContext.getAudioContext().playGameMusic();
    }

    @Override
    public void render(float delta) {
        this.session.beginFrame();
        this.time += delta;

        if(!this.paused) {
            this.inputHandler.setDelta(delta);
            this.inputHandler.handleInput();
            this.inputHandler.updateCamera();
        }

        this.cam.position.x = (this.cam.position.x + WORLD_WIDTH) % WORLD_WIDTH;
        this.cam.update();
        this.projection.setProjectionMatrix(this.cam.combined);

        WgScreenUtils.clear(1, 1, 1, 1);
        this.session.mapView().update();
        this.session.mapView().render(this.projection, this.cam, this.time);
        this.mapForcesPresenter.follow(this.cam);

        for (int i = 0; i < this.presenters.size(); i++) {
            this.presenters.get(i).update(delta);
        }

        this.stage.act();
        this.stage.draw();
        this.session.endFrame();
    }

    @Override
    public void resize(int width, int height) {
        this.cam.viewportWidth = width / 2f;
        this.cam.viewportHeight = height / 2f;
        this.cam.update();

        this.stage.getViewport().update(width, height, true);
        ((WgCustomStage) this.stage).updateRendererProjection();
    }

    @Override
    public void pause() {
        this.paused = true;
    }

    @Override
    public void resume() {
        this.paused = false;
    }

    @Override
    public void hide() {

    }

    @Override
    public void setInputEnabled(boolean enabled) {
        if (enabled) {
            this.multiplexer.addProcessor(this.inputHandler);
            this.setAllStageTouchable(true);
        } else {
            this.multiplexer.removeProcessor(this.inputHandler);
            this.setAllStageTouchable(false);
        }
    }

    @Override
    public void toggleEconomyPanel() {
        this.productionPresenter.close();
        this.countryRankingPresenter.close();
        this.politicsPanelPresenter.close();
        this.diplomacyPanelPresenter.close();
        this.economyPanelPresenter.open();
    }

    @Override
    public void toggleCountryRankingPanel() {
        this.productionPresenter.close();
        this.economyPanelPresenter.close();
        this.politicsPanelPresenter.close();
        this.diplomacyPanelPresenter.close();
        this.countryRankingPresenter.toggle();
    }

    @Override
    public void togglePoliticsPanel() {
        this.productionPresenter.close();
        this.economyPanelPresenter.close();
        this.countryRankingPresenter.close();
        this.diplomacyPanelPresenter.close();
        this.politicsPanelPresenter.open();
    }

    @Override
    public void toggleProductionPanel() {
        this.economyPanelPresenter.close();
        this.countryRankingPresenter.close();
        this.politicsPanelPresenter.close();
        this.diplomacyPanelPresenter.close();
        this.productionPresenter.toggle();
    }

    @Override
    public void toggleOutliner() {
        this.militaryPresenter.toggleOutliner();
    }

    @Override
    public void toggleDiplomacyPanel() {
        this.openDiplomacyPanel(-1);
    }

    @Override
    public void openWarPanel(long warId) {
        this.warPresenter.open(warId);
    }

    @Override
    public void stopTime() {
        this.topBarPresenter.stopTime();
    }

    private void openDiplomacyPanel(int countryIndex) {
        this.productionPresenter.close();
        this.economyPanelPresenter.close();
        this.countryRankingPresenter.close();
        this.politicsPanelPresenter.close();
        this.diplomacyPanelPresenter.open(countryIndex);
    }

    private void setAllStageTouchable(boolean touchable) {
        for (int i = 0; i < this.stage.getActors().size; i++) {
            Actor actor = this.stage.getActors().get(i);
            if (!this.isMenuContainer(actor)) {
                actor.setTouchable(touchable ? Touchable.childrenOnly : Touchable.disabled);
            }
        }
    }

    private boolean isMenuContainer(Actor actor) {
        if (actor instanceof InGameMenu) {
            return true;
        }

        if (actor instanceof Group group) {
            for (Actor child : group.getChildren()) {
                if (this.isMenuContainer(child)) {
                    return true;

                }
            }
        }

        return false;
    }

    @Override
    public void dispose() {
        this.stage.dispose();
    }
}
