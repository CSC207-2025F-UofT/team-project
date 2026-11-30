package data_access;

import use_case.music.PlaylistStorage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.ArrayList;

public class PlaylistFileStore implements PlaylistStorage {

  // filePath 是保存歌单的文本文件位置，不是音乐文件本身。
  private final Path filePath;

  // 构造对象时传入要读写的文件位置。
  public PlaylistFileStore(Path filePath) {
    this.filePath = filePath;
  }

  // 第一行保存选中曲目的标识：内置曲目使用 BUILT_IN，本地曲目使用文件路径。
  // 第一行保存选中曲目，后面的每一行保存一个导入路径。
  @Override
  public void savePlaylist(String selectedTrack, List<String> trackPaths)
      throws IOException {
    List<String> lines = new ArrayList<>();
    lines.add(selectedTrack);
    // 从第二行开始，每行保存一条导入文件路径。这里只保存路径，不复制音频文件。
    lines.addAll(trackPaths);
    // 每次以 UTF-8 覆盖旧内容，调用方须传入当前全部导入路径。
    Files.write(filePath, lines, StandardCharsets.UTF_8);
  }

  // 按保存顺序读取。调用方根据第一行恢复选择，根据后续各行恢复导入的曲目。
  @Override
  public List<String> loadPlaylist() throws IOException {
    // 第一次启动时还没有保存文件，默认选中内置曲目。
    // BUILT_IN 是约定的标识，表示默认选择内置曲目，并非本地文件路径。
    if (Files.notExists(filePath)) {
      return List.of("BUILT_IN");
    }

    // 按行读取为字符串列表。读取失败时 IOException 会交给调用方处理。
    List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);

    // 如果文件存在但为空，也使用默认选择。
    // 空文件没有第一行可读取，因此返回仅包含 BUILT_IN 的默认列表。
    if (lines.isEmpty()) {
      return List.of("BUILT_IN");
    }

    return lines;
  }

  // 临时手动检查入口，验证保存、读取和文件不存在时的默认值。
  public static void main(String[] args) throws IOException {
    // 创建独立临时文件，避免测试覆盖实际用户的歌单。
    Path testFile = Files.createTempFile("playlist-test-", ".txt");
    PlaylistFileStore store = new PlaylistFileStore(testFile);

    List<String> paths = List.of(
        "D:/Music/demo1.wav",
        "D:/Music/demo2.wav"
    );

    store.savePlaylist("D:/Music/demo2.wav", paths);

    List<String> loadedLines = store.loadPlaylist();
    System.out.println("Selected track: " + loadedLines.get(0));
    System.out.println("Imported paths: " + loadedLines.subList(1, loadedLines.size()));

    // 删除测试文件，再模拟第一次启动时没有保存文件的情况。
    Files.delete(testFile);
    System.out.println("First launch: " + store.loadPlaylist());

    // 创建一个空的临时文件，检查空文件能否恢复默认选择。
    Path emptyFile = Files.createTempFile("playlist-empty-", ".txt");
    PlaylistFileStore emptyStore = new PlaylistFileStore(emptyFile);

    System.out.println("Empty file: " + emptyStore.loadPlaylist());

// 检查结束后删除这个临时文件。
    Files.delete(emptyFile);
  }
}
