package com.terrain.use_case.apply_features;

import java.util.Random;

import com.terrain.entity.model.TerrainMap;
import com.terrain.entity.model.feature.parameter.CoordinateParameter;
import com.terrain.entity.model.feature.parameter.NumberParameter;

import de.articdive.jnoise.pipeline.JNoise;

public class MountainFeature extends Feature implements MountainNoise {
    private final NumberParameter height = number("Height", 100, 1, 1000);
    private final CoordinateParameter location = coordinate("Location", 0, 0);
    private final BlobParameters blobParameters = createBlobParameters(); 

    @Override
    public String getName() {
        return "Mountain";
    }

    @Override
    public BlobParameters getBlobParameters() {
        return blobParameters;
    }

    @Override
    public void apply(TerrainMap map, Random random) {
        // this is how the parameters are accessed
        double h = height.getValue();
        double radius = blobParameters.radius.getValue();
        double noiseAmplitude = blobParameters.noiseAmplitude.getValue() * 0.5;
        double noiseScale = blobParameters.noiseScale.getValue();
        JNoise noise = octavedNoise(random);

        // TODO: raise elevation around the peak using octaves
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                if (distance(x, y, location.getX(), location.getY()) < radius) {
                    double noiseValue = noise.evaluateNoise(x, y);
                    double distance = distance(x, y, location.getX(), location.getY());
                    double reductionFactor = (1 - distance / radius);
                    map.getTile(x, y).increaseElevation((noiseValue + 1) * h * reductionFactor);
                }
            }
        }
    }

    public double distance(double x1, double y1, double x2, double y2) {
        return Math.sqrt(Math.pow((x1 - x2), 2) + Math.pow((y1- y2), 2));
    }
}
