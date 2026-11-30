package audio;

import entity.MusicTrack;
import use_case.music.MusicFileAccess;
import java.io.File;
import java.io.IOException;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;

/** Checks local WAV files using Java Sound. */
public class WavFileAccess implements MusicFileAccess {
  @Override
  public MusicTrack read(String path) throws IOException {
    File file = new File(path);
    if (!file.isFile()) {
      throw new IOException("File not found");
    }
    try {
      if (!AudioFileFormat.Type.WAVE.equals(AudioSystem.getAudioFileFormat(file).getType())) {
        throw new IOException("Not a WAV file");
      }
    } catch (UnsupportedAudioFileException e) {
      throw new IOException("Unsupported audio file", e);
    }
    return new MusicTrack(file.getName(), file.toURI().toURL(), file.getAbsolutePath());
  }
}
