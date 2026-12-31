package com.populaire.projetguerrefroide.simulation;

import com.github.tommyettinger.ds.BinaryHeap;
import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.Routes;
import com.populaire.projetguerrefroide.component.SeaRoutes;
import com.populaire.projetguerrefroide.component.SeaRoutesView;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.World;

public final class SeaSearch {
    public static final float UNREACHABLE = Float.MAX_VALUE;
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
        return this.explore(world, countryId, fromId, 0L);
    }

    public float port(World world, long countryId, long fromId, long portId) {
        return this.explore(world, countryId, fromId, portId);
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

    private float explore(World world, long countryId, long fromId, long portId) {
        this.prepare(world);
        this.stamp++;
        this.heap.clear();
        this.visit(world.obtainEntityView(fromId).<SeaRoutesView>getView(SeaRoutes.class).index(), fromId, 0f, null);
        while (this.heap.notEmpty()) {
            Node node = this.heap.pop();
            float distance = node.value;
            boolean land = node.province < this.landCount;
            if (land && (portId == 0L ? this.harbour(world, countryId, node.provinceId) : node.provinceId == portId)) {
                this.reached = node;
                return distance;
            }
            if (land && node.previous != null) {
                continue;
            }
            SeaRoutesView routes = world.obtainEntityView(node.provinceId).getView(SeaRoutes.class);
            for (int k = 0; k < routes.count(); k++) {
                this.visit(routes.provinceIndexes(k), routes.provinceIds(k), distance + routes.distances(k), node);
            }
        }
        return UNREACHABLE;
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
