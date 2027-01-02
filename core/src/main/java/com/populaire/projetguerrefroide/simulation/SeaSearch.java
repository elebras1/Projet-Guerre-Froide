package com.populaire.projetguerrefroide.simulation;

import com.github.tommyettinger.ds.BinaryHeap;
import com.github.tommyettinger.ds.FloatList;
import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryView;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.Routes;
import com.populaire.projetguerrefroide.component.SeaRoutes;
import com.populaire.projetguerrefroide.component.SeaRoutesView;
import com.populaire.projetguerrefroide.component.SeaZone;
import com.populaire.projetguerrefroide.component.SeaZoneMember;
import com.populaire.projetguerrefroide.component.SeaZoneMemberView;
import com.populaire.projetguerrefroide.component.SeaZoneView;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.World;

public final class SeaSearch {
    public static final float UNREACHABLE = Float.MAX_VALUE;
    private static final long ANY_ZONE = -1L;
    private final EcsConstants ecsConstants;
    private final BinaryHeap<Node> heap = new BinaryHeap<>();
    private Node[] nodes = new Node[0];
    private int landCount;
    private int stamp;
    private Node reached;

    public SeaSearch(EcsConstants ecsConstants) {
        this.ecsConstants = ecsConstants;
    }

    public float nearestPort(World world, long countryId, long fromId) {
        return this.explore(world, countryId, fromId, 0L, 0L);
    }

    public float port(World world, long countryId, long fromId, long portId) {
        return this.explore(world, countryId, fromId, portId, 0L);
    }

    public float nearestZone(World world, long countryId, long fromId) {
        return this.explore(world, countryId, fromId, 0L, ANY_ZONE);
    }

    public float zone(World world, long countryId, long fromId, long zoneId) {
        return this.explore(world, countryId, fromId, 0L, zoneId);
    }

    public void zones(World world, long fromId, FloatList distances) {
        this.start(world, fromId);
        while (this.heap.notEmpty()) {
            Node node = this.heap.pop();
            float distance = node.value;
            if (node.province >= this.landCount && this.station(world, node.provinceId, ANY_ZONE)) {
                int zone = world.obtainEntityView(world.obtainEntityView(node.provinceId).<SeaZoneMemberView>getView(SeaZoneMember.class).zoneId()).<SeaZoneView>getView(SeaZone.class).index();
                distances.set(zone, Math.min(distances.get(zone), distance));
            }
            this.expand(world, node, distance);
        }
    }

    public long reachedId() {
        return this.reached.provinceId;
    }

    public void appendRoute(LongList provinceIds) {
        int first = provinceIds.size();
        for (Node node = this.reached; node != null; node = node.previous) {
            provinceIds.add(node.provinceId);
        }
        for (int low = first, high = provinceIds.size() - 1; low < high; low++, high--) {
            long provinceId = provinceIds.get(low);
            provinceIds.set(low, provinceIds.get(high));
            provinceIds.set(high, provinceId);
        }
    }

    public boolean harbour(World world, long countryId, long provinceId) {
        if (world.obtainEntityView(provinceId).<ProvinceMilitaryView>getView(ProvinceMilitary.class).portLevel() <= 0) {
            return false;
        }
        ProvinceView province = world.obtainEntityView(provinceId).getView(Province.class);
        return (WarUtils.access(world, this.ecsConstants, countryId, province.controllerId(), province.ownerId()) & WarUtils.SAFE) != 0;
    }

    private float explore(World world, long countryId, long fromId, long portId, long zoneId) {
        this.start(world, fromId);
        while (this.heap.notEmpty()) {
            Node node = this.heap.pop();
            float distance = node.value;
            boolean land = node.province < this.landCount;
            if (zoneId != 0L ? !land && this.station(world, node.provinceId, zoneId) : land && (portId == 0L ? this.harbour(world, countryId, node.provinceId) : node.provinceId == portId)) {
                this.reached = node;
                return distance;
            }
            this.expand(world, node, distance);
        }
        return UNREACHABLE;
    }

    private void start(World world, long fromId) {
        this.prepare(world);
        this.stamp++;
        this.heap.clear();
        this.visit(world.obtainEntityView(fromId).<SeaRoutesView>getView(SeaRoutes.class).index(), fromId, 0f, null);
    }

    private void expand(World world, Node node, float distance) {
        if (node.province < this.landCount && node.previous != null) {
            return;
        }
        SeaRoutesView routes = world.obtainEntityView(node.provinceId).getView(SeaRoutes.class);
        for (int k = 0; k < routes.count(); k++) {
            this.visit(routes.provinceIndexes(k), routes.provinceIds(k), distance + routes.distances(k), node);
        }
    }

    private boolean station(World world, long provinceId, long zoneId) {
        EntityView province = world.obtainEntityView(provinceId);
        if (!province.has(SeaZoneMember.class) || province.has(this.ecsConstants.seaCanalTag())) {
            return false;
        }
        return zoneId == ANY_ZONE || province.<SeaZoneMemberView>getView(SeaZoneMember.class).zoneId() == zoneId;
    }

    private void visit(int province, long provinceId, float distance, Node previous) {
        Node node = this.nodes[province];
        if (node.stamp != this.stamp) {
            node.stamp = this.stamp;
            node.provinceId = provinceId;
            node.previous = previous;
            this.heap.add(node, distance);
        } else if (distance < node.value) {
            node.previous = previous;
            this.heap.setValue(node, distance);
        }
    }

    private void prepare(World world) {
        this.landCount = world.count(Routes.class);
        int provinceCount = this.landCount + world.count(SeaRoutes.class);
        if (this.nodes.length != provinceCount) {
            this.nodes = new Node[provinceCount];
            for (int province = 0; province < provinceCount; province++) {
                this.nodes[province] = new Node(province);
            }
        }
    }

    private static final class Node extends BinaryHeap.Node {
        private final int province;
        private long provinceId;
        private Node previous;
        private int stamp;

        private Node(int province) {
            super(0f);
            this.province = province;
        }
    }
}
