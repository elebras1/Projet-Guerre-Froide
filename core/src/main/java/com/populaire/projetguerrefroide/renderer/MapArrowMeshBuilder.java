package com.populaire.projetguerrefroide.renderer;

import com.badlogic.gdx.math.MathUtils;
import com.github.tommyettinger.ds.FloatList;
import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.protocol.catalog.ProvinceTable;
import com.populaire.projetguerrefroide.protocol.response.FormationRoutes;

import static com.populaire.projetguerrefroide.ProjetGuerreFroide.WORLD_WIDTH;

public class MapArrowMeshBuilder {
    public static final int VERTEX_SIZE = 7;
    private static final int SEGMENTS_PER_STEP = 6;
    private static final float TEXTURE_SIZE = 64f;
    private static final float HEAD_START = 36f;
    private static final float SHAFT_U = 16f / TEXTURE_SIZE;
    private static final float ROW_HEIGHT = 0.25f;
    private static final float HEAD_LENGTH = (TEXTURE_SIZE - HEAD_START) / TEXTURE_SIZE;
    private static final float WIDTH_ON_MAP = 10f;
    private static final float MINIMUM_WIDTH_ON_SCREEN = 16f;
    private static final float SHORTEST_ROUTE_WIDTHS = 0.75f;
    private static final float SELECTED_ALPHA = 1f;
    private static final float OTHER_ALPHA = 0.5f;
    private final ProvinceTable provinces;
    private final FloatList controls = new FloatList();
    private final FloatList points = new FloatList();
    private final FloatList distances = new FloatList();
    private final FloatList vertices = new FloatList();

    public MapArrowMeshBuilder(ProvinceTable provinces) {
        this.provinces = provinces;
    }

    public static float width(float worldPerPixel) {
        return Math.max(WIDTH_ON_MAP, MINIMUM_WIDTH_ON_SCREEN * worldPerPixel);
    }

    public FloatList build(FormationRoutes routes, LongList selectedFormations, float width) {
        this.vertices.clear();
        this.addRoutes(routes, selectedFormations, width, false);
        this.addRoutes(routes, selectedFormations, width, true);
        return this.vertices;
    }

    private void addRoutes(FormationRoutes routes, LongList selectedFormations, float width, boolean selected) {
        for (int route = 0; route < routes.count(); route++) {
            if (selectedFormations.contains(routes.formationId(route)) == selected && !this.drawn(routes, selectedFormations, route, selected)) {
                this.addRoute(routes, route, width, selected ? SELECTED_ALPHA : OTHER_ALPHA);
            }
        }
    }

    private boolean drawn(FormationRoutes routes, LongList selectedFormations, int route, boolean selected) {
        for (int other = 0; other < route; other++) {
            if (routes.origin(other) == routes.origin(route) && routes.destination(other) == routes.destination(route) && routes.advancing(other) == routes.advancing(route)
                && selectedFormations.contains(routes.formationId(other)) == selected) {
                return true;
            }
        }
        return false;
    }

    private void addRoute(FormationRoutes routes, int route, float width, float alpha) {
        this.collectControls(routes, route);
        this.collectPoints();
        int last = this.distances.size() - 1;
        float total = this.distances.get(last);
        float arrowWidth = Math.min(width, total / SHORTEST_ROUTE_WIDTHS);
        float halfWidth = arrowWidth / 2f;
        float shaftEnd = total - HEAD_LENGTH * arrowWidth;
        float row = routes.advancing(route) ? 2f * ROW_HEIGHT : 0f;
        float progress = routes.progress(route);
        int point = 0;
        while (this.distances.get(point) < shaftEnd) {
            int before = Math.max(point - 1, 0);
            this.addPair(this.pointX(point), this.pointY(point), this.pointX(point + 1) - this.pointX(before), this.pointY(point + 1) - this.pointY(before),
                halfWidth, SHAFT_U, row, this.distances.get(point) / total, progress, alpha, point == 0);
            point++;
        }
        float share = (shaftEnd - this.distances.get(point - 1)) / (this.distances.get(point) - this.distances.get(point - 1));
        float baseX = MathUtils.lerp(this.pointX(point - 1), this.pointX(point), share);
        float baseY = MathUtils.lerp(this.pointY(point - 1), this.pointY(point), share);
        float tipX = this.pointX(last);
        float tipY = this.pointY(last);
        float headX = tipX - baseX;
        float headY = tipY - baseY;
        this.addPair(baseX, baseY, headX, headY, halfWidth, SHAFT_U, row, shaftEnd / total, progress, alpha, false);
        float headScale = HEAD_LENGTH * arrowWidth / (float) Math.sqrt(headX * headX + headY * headY);
        this.addPair(baseX, baseY, headX, headY, halfWidth, HEAD_START / TEXTURE_SIZE, row, shaftEnd / total, progress, alpha, true);
        this.addPair(baseX + headX * headScale, baseY + headY * headScale, headX, headY, halfWidth, 1f, row, 1f, progress, alpha, false);
    }

    private void collectControls(FormationRoutes routes, int route) {
        this.controls.clear();
        float previousX = this.provinces.positionX(routes.origin(route));
        for (int position = routes.start(route); position < routes.end(route); position++) {
            float x = this.provinces.positionX(routes.province(position));
            while (x - previousX > WORLD_WIDTH / 2f) {
                x -= WORLD_WIDTH;
            }
            while (previousX - x > WORLD_WIDTH / 2f) {
                x += WORLD_WIDTH;
            }
            this.controls.add(x);
            this.controls.add(this.provinces.positionY(routes.province(position)));
            previousX = x;
        }
    }

    private void collectPoints() {
        this.points.clear();
        this.distances.clear();
        int steps = this.controls.size() / 2 - 1;
        this.addPoint(this.controls.get(0), this.controls.get(1));
        for (int step = 0; step < steps; step++) {
            int before = Math.max(step - 1, 0) * 2;
            int start = step * 2;
            int end = start + 2;
            int after = Math.min(step + 2, steps) * 2;
            for (int segment = 1; segment <= SEGMENTS_PER_STEP; segment++) {
                float t = segment / (float) SEGMENTS_PER_STEP;
                this.addPoint(curve(this.controls.get(before), this.controls.get(start), this.controls.get(end), this.controls.get(after), t),
                    curve(this.controls.get(before + 1), this.controls.get(start + 1), this.controls.get(end + 1), this.controls.get(after + 1), t));
            }
        }
    }

    private static float curve(float before, float start, float end, float after, float t) {
        return 0.5f * (2f * start + (end - before) * t + (2f * before - 5f * start + 4f * end - after) * t * t + (3f * start - before - 3f * end + after) * t * t * t);
    }

    private void addPoint(float x, float y) {
        int count = this.distances.size();
        float distance = 0f;
        if (count > 0) {
            float dx = x - this.pointX(count - 1);
            float dy = y - this.pointY(count - 1);
            distance = this.distances.get(count - 1) + (float) Math.sqrt(dx * dx + dy * dy);
        }
        this.points.add(x);
        this.points.add(y);
        this.distances.add(distance);
    }

    private float pointX(int point) {
        return this.points.get(point * 2);
    }

    private float pointY(int point) {
        return this.points.get(point * 2 + 1);
    }

    private void addPair(float x, float y, float directionX, float directionY, float halfWidth, float u, float row, float along, float progress, float alpha, boolean first) {
        float length = (float) Math.sqrt(directionX * directionX + directionY * directionY);
        float normalX = -directionY / length * halfWidth;
        float normalY = directionX / length * halfWidth;
        if (first && !this.vertices.isEmpty()) {
            int end = this.vertices.size();
            for (int i = end - VERTEX_SIZE; i < end; i++) {
                this.vertices.add(this.vertices.get(i));
            }
            this.addVertex(x + normalX, y + normalY, u, row, along, progress, alpha);
        }
        this.addVertex(x + normalX, y + normalY, u, row, along, progress, alpha);
        this.addVertex(x - normalX, y - normalY, u, row + ROW_HEIGHT, along, progress, alpha);
    }

    private void addVertex(float x, float y, float u, float v, float along, float progress, float alpha) {
        this.vertices.add(x);
        this.vertices.add(y);
        this.vertices.add(u);
        this.vertices.add(v);
        this.vertices.add(along);
        this.vertices.add(progress);
        this.vertices.add(alpha);
    }
}
