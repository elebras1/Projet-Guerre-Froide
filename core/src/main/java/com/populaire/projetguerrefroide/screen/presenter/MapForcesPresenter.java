package com.populaire.projetguerrefroide.screen.presenter;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.utils.CharArray;
import com.github.tommyettinger.ds.IntIntMap;
import com.github.tommyettinger.ds.IntList;
import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.ObjectList;
import com.populaire.projetguerrefroide.protocol.catalog.ProvinceTable;
import com.populaire.projetguerrefroide.protocol.request.RequestKind;
import com.populaire.projetguerrefroide.protocol.response.MapForces;
import com.populaire.projetguerrefroide.screen.GameFlowHandler;
import com.populaire.projetguerrefroide.screen.GameSession;
import com.populaire.projetguerrefroide.ui.UiContext;
import com.populaire.projetguerrefroide.ui.UiState;
import com.populaire.projetguerrefroide.ui.request.RequestWatch;
import com.populaire.projetguerrefroide.ui.view.war.MapCounter;
import com.populaire.projetguerrefroide.ui.view.war.WarDrawables;
import com.populaire.projetguerrefroide.ui.widget.UiBuilder;

import static com.populaire.projetguerrefroide.ProjetGuerreFroide.WORLD_WIDTH;

public class MapForcesPresenter extends RequestingPresenter {
    private static final float VISIBLE_ZOOM = 0.8f;
    private static final float CLOSE_ZOOM = 0.4f;
    private static final float STACK_GAP = 4f;
    private static final int[] ACTIVITY_RANKS = {0, 2, 5, 3, 1, 4};
    private final UiContext uiContext;
    private final GameFlowHandler gameFlowHandler;
    private final LongIntMap stackIndexes = new LongIntMap();
    private final IntIntMap provinceFirstStacks = new IntIntMap();
    private final IntList stackProvinces = new IntList();
    private final IntList stackCountries = new IntList();
    private final IntList stackCounts = new IntList();
    private final IntList stackLeaders = new IntList();
    private final IntList stackActivities = new IntList();
    private final IntList stackFirstFormations = new IntList();
    private final IntList stackLastFormations = new IntList();
    private final IntList stackNext = new IntList();
    private final IntList stackSlots = new IntList();
    private final IntList stackPeers = new IntList();
    private final IntList formationNext = new IntList();
    private final ObjectList<MapCounter> counters = new ObjectList<>();
    private final CharArray tooltip = new CharArray(256);
    private UiBuilder ui;
    private Stage stage;
    private Group layer;
    private WarDrawables drawables;
    private MapForces forces;
    private int appliedVersion;
    private float cameraX;
    private float cameraY;
    private float worldPerPixelX;
    private float worldPerPixelY;
    private float zoom = Float.MAX_VALUE;

    public MapForcesPresenter(GameSession session, UiContext uiContext, GameFlowHandler gameFlowHandler) {
        super(session);
        this.uiContext = uiContext;
        this.gameFlowHandler = gameFlowHandler;
    }

    @Override
    public void initialize(Stage stage) {
        this.ui = new UiBuilder(this.uiContext);
        this.stage = stage;
        this.drawables = new WarDrawables(this.ui);
        this.layer = new Group();
        this.layer.setTransform(false);
        this.layer.setTouchable(Touchable.childrenOnly);
        stage.addActor(this.layer);
        this.layer.toBack();
        this.watch(RequestKind.MAP_FORCES, new MapForces(), new MapForces(), () -> this.zoom <= VISIBLE_ZOOM, params -> {
        }, RequestWatch.Staleness.EVERY_REVISION, this::applyForces);
    }

    public void follow(OrthographicCamera camera) {
        this.cameraX = camera.position.x;
        this.cameraY = camera.position.y;
        this.zoom = camera.zoom;
        this.worldPerPixelX = camera.zoom * camera.viewportWidth / this.stage.getWidth();
        this.worldPerPixelY = camera.zoom * camera.viewportHeight / this.stage.getHeight();
    }

    public boolean contains(Actor actor) {
        return actor.isDescendantOf(this.layer);
    }

    @Override
    protected void afterRequests(float delta) {
        if (this.zoom > VISIBLE_ZOOM || this.forces == null) {
            this.layer.setVisible(false);
            return;
        }
        this.layer.setVisible(true);
        boolean close = this.zoom <= CLOSE_ZOOM;
        float size = close ? MapCounter.CLOSE_SIZE : MapCounter.FAR_SIZE;
        float width = this.stage.getWidth();
        float height = this.stage.getHeight();
        long content = ((long) this.appliedVersion << 32) | (this.session.uiState().formationSelectionVersion() & 0xFFFFFFFFL);
        ProvinceTable provinces = this.session.uiCatalog().catalog().provinces();
        int used = 0;
        for (int stack = 0; stack < this.stackProvinces.size(); stack++) {
            int province = this.stackProvinces.get(stack);
            float dx = provinces.positionX(province) - this.cameraX;
            if (dx > WORLD_WIDTH / 2f) {
                dx -= WORLD_WIDTH;
            } else if (dx < -WORLD_WIDTH / 2f) {
                dx += WORLD_WIDTH;
            }
            float offset = (this.stackSlots.get(stack) - (this.stackPeers.get(stack) - 1) / 2f) * (size + STACK_GAP);
            float x = width / 2f + dx / this.worldPerPixelX + offset;
            float y = height / 2f + (provinces.positionY(province) - this.cameraY) / this.worldPerPixelY;
            if (x < -size || x > width + size || y < -size || y > height + size) {
                continue;
            }
            MapCounter counter = this.counter(used++);
            counter.setVisible(true);
            counter.resize(close);
            if (!counter.shows(stack, content)) {
                this.fill(counter, stack, content);
            }
            counter.setPosition(x - size / 2f, y - size / 2f);
        }
        for (int i = used; i < this.counters.size(); i++) {
            this.counters.get(i).setVisible(false);
        }
    }

    private void applyForces(MapForces forces) {
        this.forces = forces;
        this.appliedVersion++;
        this.stackIndexes.clear();
        this.provinceFirstStacks.clear();
        this.stackProvinces.clear();
        this.stackCountries.clear();
        this.stackCounts.clear();
        this.stackLeaders.clear();
        this.stackActivities.clear();
        this.stackFirstFormations.clear();
        this.stackLastFormations.clear();
        this.stackNext.clear();
        this.stackSlots.clear();
        this.stackPeers.clear();
        this.formationNext.clear();
        for (int position = 0; position < forces.count(); position++) {
            int province = forces.province(position);
            int country = forces.country(position);
            long key = ((long) province << 32) | (country & 0xFFFFFFFFL);
            int stack = this.stackIndexes.getOrDefault(key, -1);
            if (stack < 0) {
                stack = this.addStack(province, country, position);
                this.stackIndexes.put(key, stack);
            } else {
                this.joinStack(stack, position);
            }
        }
        for (int stack = 0; stack < this.stackProvinces.size(); stack++) {
            int province = this.stackProvinces.get(stack);
            int peers = 0;
            int slot = 0;
            for (int other = this.provinceFirstStacks.get(province); other >= 0; other = this.stackNext.get(other)) {
                if (other == stack) {
                    slot = peers;
                }
                peers++;
            }
            this.stackSlots.set(stack, slot);
            this.stackPeers.set(stack, peers);
        }
    }

    private int addStack(int province, int country, int position) {
        int stack = this.stackProvinces.size();
        this.stackProvinces.add(province);
        this.stackCountries.add(country);
        this.stackCounts.add(1);
        this.stackLeaders.add(position);
        this.stackActivities.add(this.forces.activity(position));
        this.stackFirstFormations.add(position);
        this.stackLastFormations.add(position);
        this.formationNext.add(-1);
        this.stackSlots.add(0);
        this.stackPeers.add(0);
        int first = this.provinceFirstStacks.getOrDefault(province, -1);
        if (first < 0 || this.stackCountries.get(first) > country) {
            this.stackNext.add(first);
            this.provinceFirstStacks.put(province, stack);
            return stack;
        }
        int previous = first;
        while (this.stackNext.get(previous) >= 0 && this.stackCountries.get(this.stackNext.get(previous)) < country) {
            previous = this.stackNext.get(previous);
        }
        this.stackNext.add(this.stackNext.get(previous));
        this.stackNext.set(previous, stack);
        return stack;
    }

    private void joinStack(int stack, int position) {
        this.stackCounts.set(stack, this.stackCounts.get(stack) + 1);
        if (this.forces.priority(position) > this.forces.priority(this.stackLeaders.get(stack))) {
            this.stackLeaders.set(stack, position);
        }
        int activity = this.forces.activity(position);
        if (ACTIVITY_RANKS[activity] > ACTIVITY_RANKS[this.stackActivities.get(stack)]) {
            this.stackActivities.set(stack, activity);
        }
        this.formationNext.add(-1);
        this.formationNext.set(this.stackLastFormations.get(stack), position);
        this.stackLastFormations.set(stack, position);
    }

    private MapCounter counter(int index) {
        if (index < this.counters.size()) {
            return this.counters.get(index);
        }
        MapCounter counter = new MapCounter(this.ui);
        counter.onSelect(() -> this.select(counter.stack()));
        counter.onHover(() -> this.showTooltip(counter.stack()), this.gameFlowHandler::hideTooltip);
        this.layer.addActor(counter);
        this.counters.add(counter);
        return counter;
    }

    private void fill(MapCounter counter, int stack, long content) {
        UiState uiState = this.session.uiState();
        boolean selected = true;
        for (int position = this.stackFirstFormations.get(stack); position >= 0; position = this.formationNext.get(position)) {
            selected &= uiState.formationSelected(this.forces.formationId(position));
        }
        int country = this.stackCountries.get(stack);
        counter.setCounter(stack, content, this.drawables.counter(this.forces.type(this.stackLeaders.get(stack))),
            this.session.uiCatalog().catalog().countries().color(country), this.stackCounts.get(stack), selected, this.stackActivities.get(stack));
    }

    private void select(int stack) {
        UiState uiState = this.session.uiState();
        if (this.stackCountries.get(stack) != uiState.playerCountry()) {
            return;
        }
        this.uiContext.getAudioContext().playClick();
        boolean adding = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT);
        boolean allSelected = true;
        for (int position = this.stackFirstFormations.get(stack); position >= 0; position = this.formationNext.get(position)) {
            allSelected &= uiState.formationSelected(this.forces.formationId(position));
        }
        if (!adding) {
            uiState.clearFormations();
        }
        for (int position = this.stackFirstFormations.get(stack); position >= 0; position = this.formationNext.get(position)) {
            long formationId = this.forces.formationId(position);
            if (adding && allSelected) {
                uiState.deselectFormation(formationId);
            } else if (!uiState.formationSelected(formationId)) {
                uiState.selectFormation(formationId, true);
            }
        }
    }

    private void showTooltip(int stack) {
        CharArray tooltip = this.tooltip;
        tooltip.clear();
        tooltip.append(this.uiContext.getLocalisation().get(this.session.uiCatalog().catalog().countries().nameId(this.stackCountries.get(stack))));
        for (int position = this.stackFirstFormations.get(stack); position >= 0; position = this.formationNext.get(position)) {
            String nameId = this.forces.nameId(position);
            tooltip.append('\n').append(this.uiContext.getLocalisation().getOrDefault(nameId, nameId));
        }
        this.gameFlowHandler.showTooltip(tooltip.toString());
    }

    @Override
    public void dispose() {
    }
}
