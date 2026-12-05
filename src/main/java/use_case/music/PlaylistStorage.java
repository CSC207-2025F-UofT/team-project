package use_case.music;

import java.io.IOException;
import java.util.List;

// 歌单存储接口：约定保存与读取操作，具体的文件读写交给实现类。
public interface PlaylistStorage {

  // 保存选中曲目的标识以及当前所有导入 WAV 文件的路径。
  void savePlaylist(
      String selectedTrack,
      List<String> trackPaths
  ) throws IOException;

  // 第一行是选中曲目标识，后续各行是导入的 WAV 文件路径。
  List<String> loadPlaylist() throws IOException;
}
