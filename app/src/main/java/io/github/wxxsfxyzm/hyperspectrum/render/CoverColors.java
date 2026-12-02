// Copyright 2026 wxxsfxyzm
// SPDX-License-Identifier: Apache-2.0

package io.github.wxxsfxyzm.hyperspectrum.render;

/** Color fields for rendering and transitions. */
final class CoverColors {
    static final int SIZE = 12;
    static final int COUNT = SIZE * SIZE;
    static final int TOP_DEFAULT = 0xeedddddd;
    static final int BOTTOM_DEFAULT = 0xcc999999;

    static long fingerprint(int[] pixels) {
        long hash = 0xcbf29ce484222325L;
        for (int pixel : pixels) { hash ^= pixel & 0xffffffffL; hash *= 0x100000001b3L; }
        return hash;
    }

    static int[] fallback() {
        return gradient(TOP_DEFAULT, BOTTOM_DEFAULT);
    }

    static int[] gradient(int top, int bottom) {
        int[] colors = new int[COUNT];
        for (int y = 0; y < SIZE; y++) {
            int color = blend(top, bottom, y / (float) (SIZE - 1));
            java.util.Arrays.fill(colors, y * SIZE, (y + 1) * SIZE, color);
        }
        return colors;
    }

    /** Resample the legacy field at texel centers for transitions on the larger ZN canvas. */
    static int[] resample(int[] field, int size) {
        if (size == SIZE) return field;
        int[] result = new int[size * size];
        for (int y = 0; y < size; y++) {
            float sy = Math.max(0f, Math.min(SIZE - 1f, (y + 0.5f) * SIZE / size - 0.5f));
            int top = (int) sy, bottom = Math.min(top + 1, SIZE - 1);
            for (int x = 0; x < size; x++) {
                float sx = Math.max(0f, Math.min(SIZE - 1f, (x + 0.5f) * SIZE / size - 0.5f));
                int left = (int) sx, right = Math.min(left + 1, SIZE - 1);
                int upper = blend(field[top * SIZE + left], field[top * SIZE + right], sx - left);
                int lower = blend(field[bottom * SIZE + left], field[bottom * SIZE + right], sx - left);
                result[y * size + x] = blend(upper, lower, sy - top);
            }
        }
        return result;
    }

    static int distinct(int[] colors) {
        return (int) java.util.Arrays.stream(colors).distinct().count();
    }

    static int blend(int from, int to, float fraction) {
        fraction = Math.max(0, Math.min(1, fraction));
        int color = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int a = (from >>> shift) & 255, b = (to >>> shift) & 255;
            color |= Math.round(a + (b - a) * fraction) << shift;
        }
        return color;
    }
}
