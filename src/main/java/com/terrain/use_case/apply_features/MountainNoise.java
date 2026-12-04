package com.terrain.use_case.apply_features;

import java.util.Random;

import de.articdive.jnoise.core.api.functions.Interpolation;
import de.articdive.jnoise.generators.noise_parameters.fade_functions.FadeFunction;
import de.articdive.jnoise.modules.octavation.fractal_functions.FractalFunction;
import de.articdive.jnoise.pipeline.JNoise;

public interface MountainNoise {
    BlobParameters getBlobParameters();

    default boolean isInBlob(double x, double y, double centerX, double centerY, double radius, double noiseAmplitude, double noiseScale, JNoise noise) {
        double scale = 1 / noiseScale;
        double noiseValue = noiseAmplitude * noise.evaluateNoise(x * scale, y * scale);
        double dx = x - centerX;
        double dy = y - centerY;

        return noiseValue + cone(dx, dy, radius) > 0; // noise - cone > 0 means inside the blob
    }
        
    default JNoise octavedNoise(Random random) {
        JNoise multiFreqNoise = JNoise.newBuilder()
                .perlin(random.nextInt() * 17, Interpolation.COSINE, FadeFunction.QUINTIC_POLY)
                .scale(0.02) // Starting (lowest) frequency
                .octavate(
                    3,                  // Octaves: number of frequency layers to combine
                    0.5,                // Persistence: how much amplitude each higher frequency keeps
                    2.0,                // Lacunarity: how much the frequency multiplies per octave
                    FractalFunction.FBM,// Fractal combination method
                    false               // Whether to normalize output strictly
                )
                .build();
        return multiFreqNoise;
    }

    private static double cone(double x, double y, double r) {
        return - Math.sqrt(Math.pow(x, 2) + Math.pow(y, 2)) + r;
    }
}
