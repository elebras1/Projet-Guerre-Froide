package com.populaire.projetguerrefroide.ui.widget;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;

public class PieChart extends Actor {
    private static final int SLICES = 180;
    private final TextureRegion white;
    private final Color[] colors;
    private final float[] shares;
    private final Color drawColor;
    private int count;
    private float total;

    public PieChart(TextureRegion white, int capacity, float diameter) {
        this.white = white;
        this.colors = new Color[capacity];
        for (int i = 0; i < capacity; i++) {
            this.colors[i] = new Color();
        }
        this.shares = new float[capacity];
        this.drawColor = new Color();
        this.setSize(diameter, diameter);
    }

    public void clearShares() {
        this.count = 0;
        this.total = 0f;
    }

    public void addShare(float share, int colorRgba) {
        if (share <= 0f) {
            return;
        }
        Color.rgba8888ToColor(this.colors[this.count], colorRgba);
        this.shares[this.count++] = share;
        this.total += share;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (this.total <= 0f) {
            return;
        }
        float radius = this.getWidth() * 0.5f;
        float centerX = this.getX() + radius;
        float centerY = this.getY() + radius;
        float thickness = 2f * radius * MathUtils.sin(MathUtils.PI / SLICES) + 1f;
        Color previous = batch.getColor();
        float previousPacked = previous.toFloatBits();
        int part = 0;
        float limit = this.shares[0] / this.total;
        for (int s = 0; s < SLICES; s++) {
            float position = (s + 0.5f) / SLICES;
            while (position > limit && part < this.count - 1) {
                part++;
                limit += this.shares[part] / this.total;
            }
            this.drawColor.set(this.colors[part]);
            this.drawColor.a *= parentAlpha * this.getColor().a;
            batch.setColor(this.drawColor);
            float angle = 90f - position * 360f;
            batch.draw(this.white, centerX, centerY - thickness * 0.5f, 0f, thickness * 0.5f, radius, thickness, 1f, 1f, angle);
        }
        batch.setPackedColor(previousPacked);
    }
}
