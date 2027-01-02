package com.populaire.projetguerrefroide.screen.presenter;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.utils.CharArray;
import com.github.tommyettinger.ds.FloatList;
import com.github.tommyettinger.ds.IntList;
import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.LongList;
import com.github.tommyettinger.ds.ObjectList;
import com.populaire.projetguerrefroide.protocol.catalog.ProvinceTable;
import com.populaire.projetguerrefroide.protocol.request.RequestKind;
import com.populaire.projetguerrefroide.protocol.response.MapForces;
import com.populaire.projetguerrefroide.screen.GameFlowHandler;
import com.populaire.projetguerrefroide.screen.GameSession;
import com.populaire.projetguerrefroide.ui.UiContext;
import com.populaire.projetguerrefroide.ui.UiState;
import com.populaire.projetguerrefroide.ui.format.TextFormat;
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
    private final LongIntMap groupIndexes = new LongIntMap();
    private final IntList groupProvinces = new IntList();
    private final IntList groupKinds = new IntList();
    private final IntList groupFirstFormations = new IntList();
    private final IntList groupLastFormations = new IntList();
    private final FloatList groupMen = new FloatList();
    private final LongList groupOrder = new LongList();
    private final IntList stackProvinces = new IntList();
    private final IntList stackKinds = new IntList();
    private final IntList stackCountries = new IntList();
    private final IntList stackCounts = new IntList();
    private final IntList stackLeaders = new IntList();
    private final IntList stackActivities = new IntList();
    private final IntList stackFirstFormations = new IntList();
    private final IntList stackLastFormations = new IntList();
    private final FloatList stackMen = new FloatList();
    private final FloatList stackOffsets = new FloatList();
    private final IntList stackFronts = new IntList();
    private final IntList formationNext = new IntList();
    private final ObjectList<MapCounter> counters = new ObjectList<>();
    private final CharArray tooltip = new CharArray(256);
    private final CharArray badge = new CharArray(16);
    private final TextFormat textFormat;
    private int layoutVersion;
    private int layoutForces = -1;
    private float layoutZoom;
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
        this.textFormat = new TextFormat(uiContext.getLocalisation());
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
        ProvinceTable provinces = this.session.uiCatalog().catalog().provinces();
        if (this.layoutForces != this.appliedVersion || this.layoutZoom != this.zoom) {
            this.group(provinces, close);
            this.place(provinces, size);
            this.layoutForces = this.appliedVersion;
            this.layoutZoom = this.zoom;
            this.layoutVersion++;
        }
        float width = this.stage.getWidth();
        float height = this.stage.getHeight();
        long content = ((long) this.layoutVersion << 32) | (this.session.uiState().formationSelectionVersion() & 0xFFFFFFFFL);
        int used = 0;
        for (int stack = 0; stack < this.stackProvinces.size(); stack++) {
            int province = this.stackProvinces.get(stack);
            float dx = wrap(provinces.positionX(province) - this.cameraX);
            float x = width / 2f + dx / this.worldPerPixelX + this.stackOffsets.get(stack);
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
    }

    private void group(ProvinceTable provinces, boolean close) {
        this.groupIndexes.clear();
        this.groupProvinces.clear();
        this.groupKinds.clear();
        this.groupFirstFormations.clear();
        this.groupLastFormations.clear();
        this.groupMen.clear();
        this.formationNext.clear();
        for (int position = 0; position < this.forces.count(); position++) {
            this.formationNext.add(-1);
            long key = this.groupKey(provinces, position, close);
            int group = this.groupIndexes.getOrDefault(key, -1);
            if (group < 0) {
                this.groupIndexes.put(key, this.groupProvinces.size());
                this.groupProvinces.add(this.forces.province(position));
                this.groupKinds.add(this.forces.camp(position) * 2 + (this.forces.fleet(position) ? 1 : 0));
                this.groupFirstFormations.add(position);
                this.groupLastFormations.add(position);
                this.groupMen.add(this.forces.men(position));
                continue;
            }
            if (this.forces.men(position) > this.forces.men(this.groupFirstFormations.get(group))) {
                this.groupProvinces.set(group, this.forces.province(position));
            }
            this.formationNext.set(this.groupLastFormations.get(group), position);
            this.groupLastFormations.set(group, position);
            this.groupMen.set(group, this.groupMen.get(group) + this.forces.men(position));
        }
    }

    private long groupKey(ProvinceTable provinces, int position, boolean close) {
        long country = this.forces.country(position);
        int province = this.forces.province(position);
        if (this.forces.fleet(position)) {
            country |= 1L << 61;
        }
        if (close) {
            return ((long) province << 32) | country;
        }
        int front = this.forces.front(position);
        if (front != MapForces.NO_FRONT) {
            return Long.MIN_VALUE | ((long) front << 32) | this.forces.camp(position);
        }
        if (provinces.isSea(province)) {
            return (1L << 60) | ((long) provinces.seaZoneIndex(province) << 32) | country;
        }
        return (1L << 62) | ((long) provinces.regionIndex(province) << 32) | country;
    }

    private void place(ProvinceTable provinces, float size) {
        this.stackProvinces.clear();
        this.stackKinds.clear();
        this.stackCountries.clear();
        this.stackCounts.clear();
        this.stackLeaders.clear();
        this.stackActivities.clear();
        this.stackFirstFormations.clear();
        this.stackLastFormations.clear();
        this.stackMen.clear();
        this.stackOffsets.clear();
        this.stackFronts.clear();
        this.groupOrder.clear();
        for (int group = 0; group < this.groupProvinces.size(); group++) {
            this.groupOrder.add(((long) (Integer.MAX_VALUE - (int) this.groupMen.get(group)) << 32) | group);
        }
        this.groupOrder.sort();
        for (int i = 0; i < this.groupOrder.size(); i++) {
            int group = (int) this.groupOrder.get(i);
            int province = this.groupProvinces.get(group);
            float offset = 0f;
            int hit = this.overlapping(provinces, province, offset, size);
            while (hit >= 0 && this.stackKinds.get(hit) != this.groupKinds.get(group)) {
                offset += this.distance(provinces, province, offset, hit) + size + STACK_GAP;
                hit = this.overlapping(provinces, province, offset, size);
            }
            int stack = hit >= 0 ? hit : this.addStack(group, offset);
            for (int position = this.groupFirstFormations.get(group); position >= 0; ) {
                int next = this.formationNext.get(position);
                this.join(stack, position);
                position = next;
            }
        }
    }

    private float distance(ProvinceTable provinces, int province, float offset, int stack) {
        float dx = wrap(provinces.positionX(this.stackProvinces.get(stack)) - provinces.positionX(province));
        return dx / this.worldPerPixelX + this.stackOffsets.get(stack) - offset;
    }

    private int overlapping(ProvinceTable provinces, int province, float offset, float size) {
        for (int stack = 0; stack < this.stackProvinces.size(); stack++) {
            float dy = (provinces.positionY(this.stackProvinces.get(stack)) - provinces.positionY(province)) / this.worldPerPixelY;
            if (Math.abs(dy) < size && Math.abs(this.distance(provinces, province, offset, stack)) < size) {
                return stack;
            }
        }
        return -1;
    }

    private static float wrap(float dx) {
        if (dx > WORLD_WIDTH / 2f) {
            return dx - WORLD_WIDTH;
        }
        return dx < -WORLD_WIDTH / 2f ? dx + WORLD_WIDTH : dx;
    }

    private int addStack(int group, float offset) {
        int first = this.groupFirstFormations.get(group);
        this.stackProvinces.add(this.groupProvinces.get(group));
        this.stackKinds.add(this.groupKinds.get(group));
        this.stackCountries.add(this.forces.country(first));
        this.stackCounts.add(0);
        this.stackLeaders.add(first);
        this.stackActivities.add(this.forces.activity(first));
        this.stackFirstFormations.add(-1);
        this.stackLastFormations.add(-1);
        this.stackMen.add(0f);
        this.stackOffsets.add(offset);
        this.stackFronts.add(0);
        return this.stackProvinces.size() - 1;
    }

    private void join(int stack, int position) {
        this.formationNext.set(position, -1);
        int last = this.stackLastFormations.get(stack);
        if (last < 0) {
            this.stackFirstFormations.set(stack, position);
        } else {
            this.formationNext.set(last, position);
        }
        this.stackLastFormations.set(stack, position);
        this.stackCounts.set(stack, this.stackCounts.get(stack) + 1);
        this.stackMen.set(stack, this.stackMen.get(stack) + this.forces.men(position));
        if (this.zoom > CLOSE_ZOOM && this.forces.front(position) != MapForces.NO_FRONT) {
            this.stackFronts.set(stack, 1);
        }
        if (this.forces.country(position) == this.session.uiState().playerCountry()) {
            this.stackCountries.set(stack, this.forces.country(position));
        }
        if (this.forces.priority(position) > this.forces.priority(this.stackLeaders.get(stack))) {
            this.stackLeaders.set(stack, position);
        }
        int activity = this.forces.activity(position);
        if (ACTIVITY_RANKS[activity] > ACTIVITY_RANKS[this.stackActivities.get(stack)]) {
            this.stackActivities.set(stack, activity);
        }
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
        int own = 0;
        boolean selected = true;
        for (int position = this.stackFirstFormations.get(stack); position >= 0; position = this.formationNext.get(position)) {
            if (this.forces.country(position) == uiState.playerCountry()) {
                own++;
                selected &= uiState.formationSelected(this.forces.formationId(position));
            }
        }
        CharArray badge = this.badge;
        badge.clear();
        boolean front = this.stackFronts.get(stack) == 1;
        if (front) {
            this.textFormat.appendCompact(badge, Math.round(this.stackMen.get(stack)));
        } else if (this.stackCounts.get(stack) > 1) {
            badge.append(this.stackCounts.get(stack));
        }
        counter.setCounter(stack, content, this.drawables.counter(this.forces.type(this.stackLeaders.get(stack))),
            this.session.uiCatalog().catalog().countries().color(this.stackCountries.get(stack)), badge, own > 0 && selected, this.stackActivities.get(stack), this.forces.fleet(this.stackLeaders.get(stack)));
    }

    private void select(int stack) {
        UiState uiState = this.session.uiState();
        int player = uiState.playerCountry();
        int own = 0;
        boolean allSelected = true;
        for (int position = this.stackFirstFormations.get(stack); position >= 0; position = this.formationNext.get(position)) {
            if (this.forces.country(position) == player) {
                own++;
                allSelected &= uiState.formationSelected(this.forces.formationId(position));
            }
        }
        if (own == 0) {
            return;
        }
        this.uiContext.getAudioContext().playClick();
        boolean adding = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT);
        if (!adding) {
            uiState.clearFormations();
        }
        for (int position = this.stackFirstFormations.get(stack); position >= 0; position = this.formationNext.get(position)) {
            if (this.forces.country(position) != player) {
                continue;
            }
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
        boolean detailed = this.stackCounts.get(stack) == 1 || this.zoom <= CLOSE_ZOOM && this.singleCountry(stack);
        if (detailed) {
            this.appendCountry(tooltip, this.stackCountries.get(stack));
            for (int position = this.stackFirstFormations.get(stack); position >= 0; position = this.formationNext.get(position)) {
                String nameId = this.forces.nameId(position);
                tooltip.append('\n').append(this.uiContext.getLocalisation().getOrDefault(nameId, nameId));
            }
        } else {
            for (int position = this.stackFirstFormations.get(stack); position >= 0; position = this.formationNext.get(position)) {
                if (!this.firstOfCountry(stack, position)) {
                    continue;
                }
                int country = this.forces.country(position);
                int count = 0;
                float men = 0f;
                for (int other = position; other >= 0; other = this.formationNext.get(other)) {
                    if (this.forces.country(other) == country) {
                        count++;
                        men += this.forces.men(other);
                    }
                }
                if (tooltip.length() > 0) {
                    tooltip.append('\n');
                }
                this.appendCountry(tooltip, country);
                tooltip.append(" : ").append(count).append(' ').append(this.uiContext.getLocalisation().get("WAR_SELECTED_FORMATIONS")).append(", ");
                this.textFormat.appendCompact(tooltip, Math.round(men));
                tooltip.append(' ').append(this.uiContext.getLocalisation().get("WAR_MEN"));
            }
        }
        this.gameFlowHandler.showTooltip(tooltip.toString());
    }

    private void appendCountry(CharArray tooltip, int country) {
        tooltip.append(this.uiContext.getLocalisation().get(this.session.uiCatalog().catalog().countries().nameId(country)));
    }

    private boolean singleCountry(int stack) {
        int first = this.stackFirstFormations.get(stack);
        for (int position = first; position >= 0; position = this.formationNext.get(position)) {
            if (this.forces.country(position) != this.forces.country(first)) {
                return false;
            }
        }
        return true;
    }

    private boolean firstOfCountry(int stack, int position) {
        for (int other = this.stackFirstFormations.get(stack); other != position; other = this.formationNext.get(other)) {
            if (this.forces.country(other) == this.forces.country(position)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void dispose() {
    }
}
