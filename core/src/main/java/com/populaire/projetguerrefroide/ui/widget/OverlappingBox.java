package com.populaire.projetguerrefroide.ui.widget;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.SnapshotArray;

public class OverlappingBox extends WidgetGroup {
    private final float spacing;
    private int align;

    public OverlappingBox(float width, float height, float spacing, boolean alignRight) {
        this.spacing = spacing;
        this.align = alignRight ? Align.right : Align.left;
        this.setTransform(false);
        this.setSize(width, height);
    }

    public void setAlign(int align) {
        this.align = align;
        this.invalidate();
    }

    @Override
    public void addActor(Actor actor) {
        this.addActorAt(0, actor);
    }

    @Override
    public void layout() {
        SnapshotArray<Actor> children = this.getChildren();
        int count = children.size;
        if (count == 0) {
            return;
        }
        float childWidth = children.get(0).getWidth();
        float step = childWidth + this.spacing;
        if (count > 1 && childWidth + step * (count - 1) > this.getWidth()) {
            step = (this.getWidth() - childWidth) / (count - 1);
        }
        float used = childWidth + step * (count - 1);
        float start = 0f;
        if (Align.isRight(this.align)) {
            start = this.getWidth() - used;
        } else if (Align.isCenterHorizontal(this.align)) {
            start = Math.round((this.getWidth() - used) / 2f);
        }
        for (int i = 0; i < count; i++) {
            Actor child = children.get(i);
            child.setPosition(start + (count - 1 - i) * step, this.getHeight() - child.getHeight());
        }
    }

    @Override
    public float getPrefWidth() {
        return this.getWidth();
    }

    @Override
    public float getPrefHeight() {
        return this.getHeight();
    }
}
