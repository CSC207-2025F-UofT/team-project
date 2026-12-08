package Development.Generators;

import UseCases.Core.MusicProfile;

public class MusicProfileGenerator {
    public static MusicProfile generate() {
        return new MusicProfile(
                GeneratorManager.getInstance().generateRandomNoun(3),
                GeneratorManager.getInstance().generateRandomNoun(),
                GeneratorManager.getInstance().generateRandomName(),
                GeneratorManager.getInstance().generateRandomName(),
                GeneratorManager.getInstance().generateRandomAdjective()
        );
    }
}
