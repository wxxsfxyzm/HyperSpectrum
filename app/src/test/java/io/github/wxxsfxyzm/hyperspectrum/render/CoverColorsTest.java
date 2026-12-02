// Copyright 2026 wxxsfxyzm
// SPDX-License-Identifier: Apache-2.0

package io.github.wxxsfxyzm.hyperspectrum.render;

import io.github.wxxsfxyzm.hyperspectrum.config.SpectrumPreferences;
import io.github.wxxsfxyzm.hyperspectrum.BuildConfig;

import org.junit.Test;
import static org.junit.Assert.*;

public class CoverColorsTest {
    @Test public void originalGradientRetainsHostArgbWithoutArtworkColorAdjustments() {
        int top = 0x997b92a8, bottom = 0x99c18558;
        int[] field = CoverColors.gradient(top, bottom);
        assertEquals(top, at(field, 0, 0));
        assertEquals(bottom, at(field, 11, 11));
        for (int y = 0; y < CoverColors.SIZE; y++) for (int x = 0; x < CoverColors.SIZE; x++) {
            assertEquals(153, at(field, x, y) >>> 24);
            assertEquals(at(field, 0, y), at(field, x, y));
        }
        field[0] = 0;
        assertEquals(top, CoverColors.gradient(top, bottom)[0]);
    }

    @Test public void defaultsDependOnBuildAndExistingColorSchemeSelectionsPersist() {
        String defaultScheme = BuildConfig.NATIVE_CAPTURE ? SpectrumPreferences.MACOS : SpectrumPreferences.ORIGINAL;
        assertEquals(defaultScheme, SpectrumPreferences.DEFAULT_COLOR_SCHEME);
        assertEquals(defaultScheme, SpectrumPreferences.colorScheme(null));
        assertEquals(defaultScheme, SpectrumPreferences.colorScheme("unknown"));
        assertEquals(defaultScheme, SpectrumPreferences.colorScheme("hyperos"));
        assertEquals(defaultScheme, SpectrumPreferences.colorScheme(SpectrumPreferences.MACOS));
        assertEquals(defaultScheme, SpectrumPreferences.colorScheme("ios"));
        assertEquals(SpectrumPreferences.ORIGINAL, SpectrumPreferences.colorScheme(SpectrumPreferences.ORIGINAL));
    }

    @Test public void nativeCanvasResamplingPreservesHostArgbEndpointsAndGradient() {
        int top = 0x997b92a8, bottom = 0x99c18558;
        int[] field = CoverColors.resample(CoverColors.gradient(top, bottom), AppleArtwork.SIZE);
        assertEquals(AppleArtwork.COUNT, field.length);
        assertEquals(top, field[0]);
        assertEquals(bottom, field[field.length - 1]);
        for (int y = 0; y < AppleArtwork.SIZE; y++) {
            int left = field[y * AppleArtwork.SIZE];
            assertEquals(153, left >>> 24);
            assertEquals(left, field[(y + 1) * AppleArtwork.SIZE - 1]);
        }
    }

    private static int at(int[] field, int x, int y) { return field[y * CoverColors.SIZE + x]; }

    @Test public void fallbackReturnsIndependentBuffers() {
        int[] fallback = CoverColors.fallback();
        fallback[0] = 0;
        assertEquals(CoverColors.TOP_DEFAULT, CoverColors.fallback()[0]);
    }

    @Test public void colorTransitionHasExactEndpointsAndIntermediateColor() {
        int a = 0xeeffff00, b = 0xee00ff00;
        assertEquals(a, CoverColors.blend(a, b, 0));
        assertEquals(b, CoverColors.blend(a, b, 1));
        assertEquals(0xee80ff00, CoverColors.blend(a, b, 0.5f));
    }
}
