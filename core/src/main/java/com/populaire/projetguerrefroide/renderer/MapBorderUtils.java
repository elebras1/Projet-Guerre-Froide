package com.populaire.projetguerrefroide.renderer;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;

public final class MapBorderUtils {
    private static final int FLAT = 0;
    private static final int FIRST_EXTENDS = 1;
    private static final int SECOND_EXTENDS = 2;
    private static final int OTHER = 3;
    private static final int NO_SHIFT = 0;
    private static final int TOWARD_FIRST = 1;
    private static final int TOWARD_SECOND = 2;

    private MapBorderUtils() {
    }

    public static void encodeEdgeShifts(ByteBuffer pixels, int width, int height) {
        IntBuffer colors = pixels.duplicate().order(ByteOrder.LITTLE_ENDIAN).asIntBuffer();
        for (int y = 0; y < height; y++) {
            int up = Math.max(y - 1, 0);
            int down = Math.min(y + 1, height - 1);
            for (int x = 0; x < width; x++) {
                int left = (x + width - 1) % width;
                int right = (x + 1) % width;
                int centre = id(colors, x, y, width);
                int rightShift = shift(centre, id(colors, right, y, width),
                    id(colors, x, up, width), id(colors, right, up, width),
                    id(colors, x, down, width), id(colors, right, down, width));
                int bottomShift = shift(centre, id(colors, x, down, width),
                    id(colors, left, y, width), id(colors, left, down, width),
                    id(colors, right, y, width), id(colors, right, down, width));
                pixels.put((y * width + x) * 4 + 3, (byte) (rightShift | bottomShift << 2));
            }
        }
    }

    private static int id(IntBuffer colors, int x, int y, int width) {
        return colors.get(y * width + x) & 0xFFFFFF;
    }

    private static int shift(int first, int second, int firstSideA, int secondSideA, int firstSideB, int secondSideB) {
        if (first == second) {
            return NO_SHIFT;
        }
        int sideA = side(first, second, firstSideA, secondSideA);
        int sideB = side(first, second, firstSideB, secondSideB);
        if (sideA == FLAT && sideB == SECOND_EXTENDS || sideA == SECOND_EXTENDS && sideB == FLAT) {
            return TOWARD_FIRST;
        }
        if (sideA == FLAT && sideB == FIRST_EXTENDS || sideA == FIRST_EXTENDS && sideB == FLAT) {
            return TOWARD_SECOND;
        }
        return NO_SHIFT;
    }

    private static int side(int first, int second, int firstSide, int secondSide) {
        if (firstSide == first && secondSide == second) {
            return FLAT;
        }
        if (firstSide == second && secondSide == second) {
            return SECOND_EXTENDS;
        }
        if (firstSide == first && secondSide == first) {
            return FIRST_EXTENDS;
        }
        return OTHER;
    }
}
