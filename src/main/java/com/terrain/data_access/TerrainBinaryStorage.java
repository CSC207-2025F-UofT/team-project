package com.terrain.data_access;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.terrain.entity.model.feature.parameter.*;
import com.terrain.use_case.apply_features.*;
import com.terrain.use_case.save_data.DataAccessInterface; // breaks CA

public class TerrainBinaryStorage implements DataAccessInterface {
    private static final byte[] MAGIC = {'T', 'M', 'A', 'P'};
    private static final int VERSION = 2;
    private static final int TAG_NUMBER = 0;
    private static final int TAG_COORDINATE = 1;
    private static final int TAG_BOOLEAN = 2;

    // writes all parameters
    private void writeParameters(DataOutputStream out, List<Parameter> params) throws IOException {
        out.writeInt(params.size());
        for (Parameter p : params) {
            switch (p) {
                case NumberParameter n -> {
                    out.writeByte(TAG_NUMBER);
                    out.writeUTF(n.label);
                    out.writeDouble(n.getValue());
                    out.writeDouble(n.min);
                    out.writeDouble(n.max);
                }
                case CoordinateParameter c -> {
                    out.writeByte(TAG_COORDINATE);
                    out.writeUTF(c.label);
                    out.writeDouble(c.getX());
                    out.writeDouble(c.getY());
                }
                case BooleanParameter b -> {
                    out.writeByte(TAG_BOOLEAN);
                    out.writeUTF(b.label);
                    out.writeBoolean(b.getValue());
                }
            }
        }
    }

    @Override
    public void save(GenerationSettings settings, File file) throws IOException {
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(file)))) {

            // 1. Header
            out.write(MAGIC);
            out.writeInt(VERSION);

            // 2. Map metadata
            long seed = settings.seed;
            out.writeLong(seed);
            writeParameters(out, settings.world.getParameters());
            writeParameters(out, settings.world.island.getParameters());

            // 3. Features in order
            int featureCount = settings.features.size();
            out.writeInt(featureCount);
            for (Feature feature : settings.features) {
                out.writeUTF(feature.getName()); // e.g. "Desert", "Forest"
                writeParameters(out, feature.getParameters());
            }
        }
    }

    private List<Parameter> readParameters(DataInputStream in) throws IOException {
        int count = in.readInt();
        List<Parameter> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(readParameter(in));
        }
        return list;
    }

    private Parameter readParameter(DataInputStream in) throws IOException {
        int tag = in.readUnsignedByte();
        String label = in.readUTF();
        return switch (tag) {
            case TAG_NUMBER     -> new NumberParameter(label, in.readDouble(), in.readDouble(), in.readDouble());
            case TAG_COORDINATE -> new CoordinateParameter(label, in.readDouble(), in.readDouble());
            case TAG_BOOLEAN    -> new BooleanParameter(label, in.readBoolean());
            default -> throw new IOException("Unknown parameter tag: " + tag);
        };
    }

    private void applyAll(ParameterSet target, List<Parameter> savedParams) {
        for (Parameter saved : savedParams) {
            for (Parameter fresh : target.getParameters()) {
                if (fresh.label.equals(saved.label)) {
                    switch (fresh) {
                        case NumberParameter t when saved instanceof NumberParameter s -> t.setValue(s.getValue());
                        case BooleanParameter t when saved instanceof BooleanParameter s -> t.setValue(s.getValue());
                        case CoordinateParameter t when saved instanceof CoordinateParameter s -> t.set(s.getX(), s.getY());
                        default -> { }
                    }
                    break;
                }
            }
        }
    }

    @Override
    public GenerationSettings load(File file) throws IOException {
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {

            // 1. Verify header
            byte[] magic = new byte[4];
            in.readFully(magic);
            if (magic[0] != 'T' || magic[1] != 'M' || magic[2] != 'A' || magic[3] != 'P') {
                throw new IOException("Invalid terrain map file header");
            }

            int version = in.readInt();
            if (version != VERSION) {
                throw new IOException("Unsupported terrain map version: " + version);
            }

            // 2. Map metadata
            long seed = in.readLong();
            GenerationSettings settings = new GenerationSettings();
            settings.seed = seed;
            applyAll(settings.world, readParameters(in));
            applyAll(settings.world.island, readParameters(in));

            // 3. Reconstruct settings
            int featureCount = in.readInt();
            for (int i = 0; i < featureCount; i++) {
                String name = in.readUTF();
                List<Parameter> savedParams = readParameters(in);

                Feature feature = switch (name) {
                    case "River"    -> new RiverFeature();
                    case "Mountain" -> new MountainFeature();
                    case "Forest" -> new ForestFeature();
                    case "Desert" -> new DesertFeature();
                    case "Lake" -> new LakeFeature();
                    default -> throw new IOException("Unknown feature: " + name);
                };

                applyAll(feature, savedParams);
                settings.features.add(feature);
            }
            return settings;
        }
    }
}