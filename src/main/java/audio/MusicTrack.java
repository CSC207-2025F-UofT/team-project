package audio;

import java.net.URL;

public class MusicTrack {
  private final String name;
  private final URL source;
  private final boolean builtIn;

  public MusicTrack(String name, URL source, boolean builtIn) {
    this.name = name;
    this.source = source;
    this.builtIn = builtIn;
  }

  public String getName() {
    return name;
  }

  public URL getSource() {
    return source;
  }

  public boolean isBuiltIn() {
    return builtIn;
  }

  // JList 会使用 toString() 显示曲目。根据来源给曲名加上对应标注。
  @Override
  public String toString() {
    if (isBuiltIn()) {
      return name + " (Built-in Music)";
    }
    return name + " (Imported Music)";
  }
}
