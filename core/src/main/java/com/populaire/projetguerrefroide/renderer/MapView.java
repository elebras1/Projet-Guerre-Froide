package com.populaire.projetguerrefroide.renderer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.glutils.PixmapTextureData;
import com.badlogic.gdx.utils.Disposable;
import com.github.tommyettinger.ds.IntList;
import com.monstrous.gdx.webgpu.graphics.WgTexture;
import com.populaire.projetguerrefroide.adapter.graphics.WgProjection;
import com.populaire.projetguerrefroide.dao.impl.MapDaoImpl;
import com.populaire.projetguerrefroide.protocol.request.MapMode;
import com.populaire.projetguerrefroide.protocol.SimulationChannel;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.catalog.Catalog;
import com.populaire.projetguerrefroide.protocol.catalog.ProvinceTable;
import com.populaire.projetguerrefroide.protocol.request.Request;
import com.populaire.projetguerrefroide.protocol.request.RequestKind;
import com.populaire.projetguerrefroide.protocol.request.Response;
import com.populaire.projetguerrefroide.protocol.response.FormationRoutes;
import com.populaire.projetguerrefroide.protocol.response.MapBuildings;
import com.populaire.projetguerrefroide.protocol.response.MapModeColors;
import com.populaire.projetguerrefroide.protocol.response.PoliticalMap;
import com.populaire.projetguerrefroide.ui.UiCatalog;
import com.populaire.projetguerrefroide.ui.UiContext;
import com.populaire.projetguerrefroide.ui.UiState;
import com.populaire.projetguerrefroide.ui.request.RequestWatch;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

import static com.populaire.projetguerrefroide.ProjetGuerreFroide.WORLD_WIDTH;

public final class MapView implements Disposable {
    private static final MapMode[] MAP_MODES = MapMode.values();
    private static final int HIGHLIGHT_BIT = 0x80;
    private final Catalog catalog;
    private final UiCatalog uiCatalog;
    private final UiContext uiContext;
    private final UiState uiState;
    private final Pixmap provincesPixmap;
    private final Pixmap mapModePixmap;
    private final Pixmap provincesColorStripesPixmap;
    private final Pixmap provincesDataPixmap;
    private final Pixmap provincesFrontsPixmap;
    private final IntBuffer mapModeColors;
    private final IntBuffer stripesColors;
    private final RequestWatch<PoliticalMap> politicalMapWatch;
    private final RequestWatch<MapModeColors> mapModeWatch;
    private final RequestWatch<MapBuildings> mapBuildingsWatch;
    private final RequestWatch<FormationRoutes> routesWatch;
    private final MapArrowMeshBuilder arrowMeshBuilder;
    private final MapBuildings appliedBuildings;
    private final IntList highlightedProvinces = new IntList();
    private MapTextures mapTextures;
    private MapRenderer mapRenderer;
    private MapMode appliedMapMode;
    private boolean politicalMapApplied;
    private long appliedOwnershipVersion;
    private boolean buildingsApplied;
    private boolean mapModeApplied;
    private boolean routesChanged;
    private long appliedSelection;
    private float appliedArrowWidth;

    public MapView(SimulationChannel channel, UiCatalog uiCatalog, UiContext uiContext, UiState uiState) {
        this.catalog = uiCatalog.catalog();
        this.uiCatalog = uiCatalog;
        this.uiContext = uiContext;
        this.uiState = uiState;
        this.mapModePixmap = this.createEmptyPixmap();
        this.provincesColorStripesPixmap = this.createEmptyPixmap();
        this.provincesDataPixmap = this.createEmptyPixmap();
        this.provincesFrontsPixmap = this.createEmptyPixmap();
        this.mapModeColors = this.mapModePixmap.getPixels().duplicate().order(ByteOrder.BIG_ENDIAN).asIntBuffer();
        this.stripesColors = this.provincesColorStripesPixmap.getPixels().duplicate().order(ByteOrder.BIG_ENDIAN).asIntBuffer();
        this.provincesPixmap = this.createProvincesPixmap();
        this.appliedBuildings = new MapBuildings();
        this.politicalMapWatch = new RequestWatch<>(new Request<>(RequestKind.POLITICAL_MAP, new PoliticalMap(), new PoliticalMap()), channel.requests(), channel.header(),
            () -> true, params -> {
            }, RequestWatch.Staleness.OWNERSHIP_OR_CONTROL, this::applyPoliticalMap);
        this.mapBuildingsWatch = new RequestWatch<>(new Request<>(RequestKind.MAP_BUILDINGS, new MapBuildings(), new MapBuildings()), channel.requests(), channel.header(),
            () -> true, params -> {
            }, RequestWatch.Staleness.OWNERSHIP_OR_MONTHLY, this::applyMapBuildings);
        this.mapModeWatch = new RequestWatch<>(new Request<>(RequestKind.MAP_MODE_COLORS, new MapModeColors(), new MapModeColors()), channel.requests(), channel.header(),
            () -> true, params -> params.option(this.uiState.mapMode().ordinal()), MapView::mapModeStale, this::applyMapModeColors);
        this.routesWatch = new RequestWatch<>(new Request<>(RequestKind.FORMATION_ROUTES, new FormationRoutes(), new FormationRoutes()), channel.requests(), channel.header(),
            () -> this.uiState.playerCountry() >= 0, params -> {
            }, RequestWatch.Staleness.EVERY_REVISION, this::applyRoutes);
        this.arrowMeshBuilder = new MapArrowMeshBuilder(this.catalog.provinces());
    }

    private static boolean mapModeStale(Response response, SimulationHeader header) {
        MapMode mode = MAP_MODES[response.params().option()];
        return switch (mode) {
            case TERRAIN, TERRAIN_2, RESOURCES, REGION -> false;
            case POLITICAL, RELATIONS -> RequestWatch.Staleness.OWNERSHIP.stale(response, header);
            case NAVAL -> RequestWatch.Staleness.OWNERSHIP_OR_CONTROL.stale(response, header);
            case IDEOLOGICAL, CULTURAL, RELIGIOUS, POPULATION -> RequestWatch.Staleness.MONTHLY.stale(response, header);
        };
    }

    private Pixmap createEmptyPixmap() {
        Pixmap pixmap = new Pixmap(256, 256, Pixmap.Format.RGBA8888);
        pixmap.setColor(0, 0, 0, 0);
        pixmap.fill();
        return pixmap;
    }

    private Pixmap createProvincesPixmap() {
        Pixmap tempProvincesPixmap = new Pixmap(Gdx.files.internal("map/provinces.bmp"));
        Pixmap pixmap = new Pixmap(tempProvincesPixmap.getWidth(), tempProvincesPixmap.getHeight(), Pixmap.Format.RGBA8888);
        pixmap.setBlending(Pixmap.Blending.None);
        pixmap.drawPixmap(tempProvincesPixmap, 0, 0);
        tempProvincesPixmap.dispose();
        MapBorderUtils.encodeEdgeShifts(pixmap.getPixels(), pixmap.getWidth(), pixmap.getHeight());
        return pixmap;
    }

    public void update() {
        this.politicalMapWatch.update();
        this.mapBuildingsWatch.update();
        this.mapModeWatch.update();
        this.routesWatch.update();
        if (this.mapRenderer == null && this.politicalMapApplied && this.buildingsApplied) {
            this.createRenderer();
        }
    }

    public boolean isReady() {
        return this.mapRenderer != null && this.mapModeApplied;
    }

    public PoliticalMap politicalMap() {
        return this.politicalMapWatch.response();
    }

    public FormationRoutes routes() {
        return this.routesWatch.response();
    }

    private void createRenderer() {
        PoliticalMap politicalMap = this.politicalMapWatch.response();
        this.mapTextures = this.createMapTextures();
        this.mapRenderer = new MapRenderer(this.catalog, this.uiContext, new MapDaoImpl(), this.mapTextures, politicalMap, this.appliedBuildings, this.uiCatalog::countryName);
        this.updateProvincesData(politicalMap);
        this.updateProvincesFronts(politicalMap);
        if (this.mapModeApplied) {
            this.mapRenderer.updateMapMode(this.appliedMapMode, this.mapModePixmap);
        }
    }

    private void applyPoliticalMap(PoliticalMap politicalMap) {
        boolean namesChanged = this.uiCatalog.applyPoliticalMap(politicalMap);
        this.stripesColors.clear();
        for (int i = 0; i < MapModeColors.SIZE; i++) {
            this.stripesColors.put(i, 0);
        }
        ProvinceTable provinces = this.catalog.provinces();
        for (int provinceIndex = 0; provinceIndex < provinces.size(); provinceIndex++) {
            int owner = politicalMap.owner(provinceIndex);
            int controller = politicalMap.controller(provinceIndex);
            if (owner == controller || controller == -1) {
                continue;
            }
            int color = provinces.color(provinceIndex);
            int red = (color >> 24) & 0xFF;
            int green = (color >> 16) & 0xFF;
            this.stripesColors.put(green * 256 + red, controller == PoliticalMap.REBELS ? this.catalog.rebelColor() : this.catalog.countries().color(controller));
        }
        if (this.mapRenderer != null) {
            this.mapRenderer.updateProvincesStripesTexture(this.provincesColorStripesPixmap);
            this.updateProvincesFronts(politicalMap);
            if (politicalMap.ownershipVersion() != this.appliedOwnershipVersion) {
                this.mapRenderer.rebuildLabels(politicalMap, this.uiCatalog::countryName);
                this.mapRenderer.rebuildBuildings(politicalMap, this.appliedBuildings);
                this.updateProvincesData(politicalMap);
            }
        }
        this.appliedOwnershipVersion = politicalMap.ownershipVersion();
        this.politicalMapApplied = true;
    }

    private void applyMapBuildings(MapBuildings mapBuildings) {
        if (this.buildingsApplied && this.appliedBuildings.sameContent(mapBuildings)) {
            return;
        }
        this.appliedBuildings.copyFrom(mapBuildings);
        this.buildingsApplied = true;
        if (this.mapRenderer != null && this.politicalMapWatch.response() != null) {
            this.mapRenderer.rebuildBuildings(this.politicalMapWatch.response(), this.appliedBuildings);
        }
    }

    private void applyMapModeColors(MapModeColors colors) {
        this.mapModeColors.clear();
        this.mapModeColors.put(colors.colors());
        this.appliedMapMode = MAP_MODES[colors.mode()];
        this.mapModeApplied = true;
        if (this.mapRenderer != null) {
            this.mapRenderer.updateMapMode(this.appliedMapMode, this.mapModePixmap);
        }
    }

    private void applyRoutes(FormationRoutes routes) {
        this.routesChanged = true;
    }

    private void updateArrows(float worldPerPixel) {
        FormationRoutes routes = this.routesWatch.response();
        long selection = this.uiState.formationSelectionVersion();
        float width = MapArrowMeshBuilder.width(worldPerPixel);
        if (routes == null || (!this.routesChanged && selection == this.appliedSelection && width == this.appliedArrowWidth)) {
            return;
        }
        this.routesChanged = false;
        this.appliedSelection = selection;
        this.appliedArrowWidth = width;
        this.mapRenderer.updateArrows(this.arrowMeshBuilder.build(routes, this.uiState.selectedFormations(), width));
    }

    private void updateProvincesData(PoliticalMap politicalMap) {
        ProvinceTable provinces = this.catalog.provinces();
        ByteBuffer provincesData = this.provincesDataPixmap.getPixels();
        for (int provinceIndex = 0; provinceIndex < provinces.size(); provinceIndex++) {
            int color = provinces.color(provinceIndex);
            int red = (color >> 24) & 0xFF;
            int green = (color >> 16) & 0xFF;
            int offset = (red + green * 256) * 4;
            int owner = politicalMap.owner(provinceIndex) + 1;
            int region = provinces.regionIndex(provinceIndex) + 1;
            provincesData.put(offset, (byte) owner);
            provincesData.put(offset + 1, (byte) (owner >> 8));
            provincesData.put(offset + 2, (byte) region);
            provincesData.put(offset + 3, (byte) (region >> 8));
        }
        this.markHighlighted(true);
        this.mapRenderer.updateProvincesDataTexture(this.provincesDataPixmap);
    }

    private void markHighlighted(boolean highlighted) {
        ProvinceTable provinces = this.catalog.provinces();
        ByteBuffer provincesData = this.provincesDataPixmap.getPixels();
        for (int i = 0; i < this.highlightedProvinces.size(); i++) {
            int color = provinces.color(this.highlightedProvinces.get(i));
            int offset = (((color >> 24) & 0xFF) + ((color >> 16) & 0xFF) * 256) * 4 + 3;
            int region = provincesData.get(offset) & ~HIGHLIGHT_BIT;
            provincesData.put(offset, (byte) (highlighted ? region | HIGHLIGHT_BIT : region));
        }
    }

    private void updateProvincesFronts(PoliticalMap politicalMap) {
        ProvinceTable provinces = this.catalog.provinces();
        ByteBuffer provincesFronts = this.provincesFrontsPixmap.getPixels();
        for (int provinceIndex = 0; provinceIndex < provinces.size(); provinceIndex++) {
            int color = provinces.color(provinceIndex);
            int red = (color >> 24) & 0xFF;
            int green = (color >> 16) & 0xFF;
            int offset = (red + green * 256) * 4;
            int fronts = politicalMap.fronts(provinceIndex);
            provincesFronts.put(offset, (byte) fronts);
            provincesFronts.put(offset + 1, (byte) (fronts >> 8));
            provincesFronts.put(offset + 2, (byte) (fronts >> 16));
            provincesFronts.put(offset + 3, (byte) (fronts >> 24));
        }
        this.mapRenderer.updateProvincesFrontsTexture(this.provincesFrontsPixmap);
    }

    private MapTextures createMapTextures() {
        PixmapTextureData mapModeTextureData = new PixmapTextureData(this.mapModePixmap, Pixmap.Format.RGBA8888, false, false);
        WgTexture mapModeTexture = new WgTexture(mapModeTextureData, "mapModeTexture", false);
        mapModeTexture.setFilter(WgTexture.TextureFilter.Nearest, WgTexture.TextureFilter.Nearest);

        PixmapTextureData provincesColorStripesTextureData = new PixmapTextureData(this.provincesColorStripesPixmap, Pixmap.Format.RGBA8888, false, false);
        WgTexture provincesStripesTexture = new WgTexture(provincesColorStripesTextureData, "provincesStripesTexture", false);
        provincesStripesTexture.setFilter(WgTexture.TextureFilter.Nearest, WgTexture.TextureFilter.Nearest);

        PixmapTextureData provincesTextureData = new PixmapTextureData(this.provincesPixmap, Pixmap.Format.RGBA8888, false, false);
        WgTexture provincesTexture = new WgTexture(provincesTextureData, "provincesTexture", false);
        provincesTexture.setFilter(WgTexture.TextureFilter.Nearest, WgTexture.TextureFilter.Nearest);

        PixmapTextureData provincesDataTextureData = new PixmapTextureData(this.provincesDataPixmap, Pixmap.Format.RGBA8888, false, false);
        WgTexture provincesDataTexture = new WgTexture(provincesDataTextureData, "provincesDataTexture", false);
        provincesDataTexture.setFilter(WgTexture.TextureFilter.Nearest, WgTexture.TextureFilter.Nearest);

        PixmapTextureData provincesFrontsTextureData = new PixmapTextureData(this.provincesFrontsPixmap, Pixmap.Format.RGBA8888, false, false);
        WgTexture provincesFrontsTexture = new WgTexture(provincesFrontsTextureData, "provincesFrontsTexture", false);
        provincesFrontsTexture.setFilter(WgTexture.TextureFilter.Nearest, WgTexture.TextureFilter.Nearest);

        WgTexture waterTexture = new WgTexture("map/terrain/sea_normal.png", true, false);
        waterTexture.setFilter(WgTexture.TextureFilter.MipMapLinearLinear, WgTexture.TextureFilter.MipMapLinearLinear);
        waterTexture.setWrap(WgTexture.TextureWrap.Repeat, WgTexture.TextureWrap.Repeat);

        Pixmap colorMapWaterPixmap = new Pixmap(Gdx.files.internal("map/terrain/colormap_water.png"));
        WgTexture colorMapWaterTexture = new WgTexture(colorMapWaterPixmap, "colorMapWaterTexture", false);
        colorMapWaterPixmap.dispose();
        colorMapWaterTexture.setFilter(WgTexture.TextureFilter.MipMapLinearLinear, WgTexture.TextureFilter.MipMapLinearLinear);

        WgTexture colorMapTexture = new WgTexture("map/terrain/colormap.png", true, false);
        colorMapTexture.setFilter(WgTexture.TextureFilter.MipMapLinearLinear, WgTexture.TextureFilter.MipMapLinearLinear);

        Pixmap terrainPixmap = new Pixmap(Gdx.files.internal("map/terrain.bmp"));
        PixmapTextureData terrainTextureData = new PixmapTextureData(terrainPixmap, Pixmap.Format.RGBA8888, false, false);
        WgTexture terrainTexture = new WgTexture(terrainTextureData, "terrainTexture", false);
        terrainPixmap.dispose();

        WgTexture stripesTexture = new WgTexture("map/terrain/stripes.png");
        stripesTexture.setFilter(WgTexture.TextureFilter.MipMapLinearLinear, WgTexture.TextureFilter.Linear);
        stripesTexture.setWrap(WgTexture.TextureWrap.Repeat, WgTexture.TextureWrap.Repeat);

        WgTexture overlayTileTexture = new WgTexture("map/terrain/map_overlay_tile.png", true, false);
        overlayTileTexture.setWrap(WgTexture.TextureWrap.Repeat, WgTexture.TextureWrap.Repeat);

        WgTexture riverBodyTexture = new WgTexture("map/terrain/river.png", true, false);
        riverBodyTexture.setWrap(WgTexture.TextureWrap.Repeat, WgTexture.TextureWrap.Repeat);

        WgTexture arrowTexture = new WgTexture("map/elements/arrows.png");
        arrowTexture.setFilter(WgTexture.TextureFilter.MipMapLinearLinear, WgTexture.TextureFilter.MipMapLinearLinear);

        FileHandle[] terrainSheetFiles = this.createTerrainTextureFiles();

        return new MapTextures(mapModeTexture, provincesTexture, provincesDataTexture, provincesFrontsTexture, waterTexture, colorMapWaterTexture, provincesStripesTexture, terrainTexture, stripesTexture, colorMapTexture, overlayTileTexture, riverBodyTexture, arrowTexture, terrainSheetFiles);
    }

    private FileHandle[] createTerrainTextureFiles() {
        FileHandle[] terrainTexturePaths = new FileHandle[64];
        String pathBase = "map/terrain/textures/";
        for (int i = 0; i < 64; i++) {
            terrainTexturePaths[i] = Gdx.files.internal(pathBase + "text_" + i + ".png");
        }
        return terrainTexturePaths;
    }

    public int provinceIndexAt(int x, int y) {
        return this.catalog.provinces().indexOfColor(this.colorAt(x, y));
    }

    public int seaZoneAt(int x, int y) {
        return this.catalog.seaZoneOfColor(this.colorAt(x, y));
    }

    private int colorAt(int x, int y) {
        x = (x + WORLD_WIDTH) % WORLD_WIDTH;
        if (y < 0 || y >= this.provincesPixmap.getHeight()) {
            return 0;
        }
        return (this.provincesPixmap.getPixel(x, y) & 0xFFFFFF00) | 255;
    }

    public void highlightProvinces(IntList provinceIndexes) {
        if (this.mapRenderer == null || this.highlightedProvinces.equals(provinceIndexes)) {
            return;
        }
        this.markHighlighted(false);
        this.highlightedProvinces.clear();
        this.highlightedProvinces.addAll(provinceIndexes);
        this.markHighlighted(true);
        this.mapRenderer.updateProvincesDataTexture(this.provincesDataPixmap);
    }

    public void highlightProvince(int provinceIndex) {
        if (this.mapRenderer == null) {
            return;
        }
        if (provinceIndex < 0) {
            this.mapRenderer.updateSelectedProvince(0f, 0f, 0f, 0f);
            return;
        }
        int color = this.catalog.provinces().color(provinceIndex);
        float r = ((color >> 24) & 0xFF) / 255f;
        float g = ((color >> 16) & 0xFF) / 255f;
        float b = ((color >> 8) & 0xFF) / 255f;
        float a = (color & 0xFF) / 255f;
        this.mapRenderer.updateSelectedProvince(r, g, b, a);
    }

    public int capitalOf(int countryIndex) {
        PoliticalMap politicalMap = this.politicalMapWatch.response();
        return politicalMap == null || countryIndex < 0 ? -1 : politicalMap.capital(countryIndex);
    }

    public int ownerOf(int provinceIndex) {
        PoliticalMap politicalMap = this.politicalMapWatch.response();
        return politicalMap == null || provinceIndex < 0 ? -1 : politicalMap.owner(provinceIndex);
    }

    public MapMode appliedMapMode() {
        return this.appliedMapMode;
    }

    public void render(WgProjection projection, OrthographicCamera cam, float time) {
        if (this.mapRenderer == null) {
            return;
        }
        this.updateArrows(cam.zoom * cam.viewportWidth / Gdx.graphics.getWidth());
        this.mapRenderer.render(projection, cam, time, this.appliedMapMode == null ? MapMode.POLITICAL : this.appliedMapMode);
    }

    @Override
    public void dispose() {
        if (this.mapRenderer != null) {
            this.mapRenderer.dispose();
        }
        this.mapModePixmap.dispose();
        this.provincesPixmap.dispose();
        this.provincesColorStripesPixmap.dispose();
        this.provincesDataPixmap.dispose();
        this.provincesFrontsPixmap.dispose();
    }
}
