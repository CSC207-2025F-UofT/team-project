package view;

import audio.MusicTrack;
import audio.WavPlayer;
import use_case.music.PlaylistStorage;

import java.awt.BorderLayout;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import java.net.URISyntaxException;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.filechooser.FileNameExtensionFilter;

public class MusicPanel extends JPanel {
  // 当前 Clip 实际加载的曲目；刚启动时 Clip 已经加载内置曲目。
  private MusicTrack currentTrack;
  // Swing 面板负责处理按钮点击，具体的音频控制交给 WavPlayer。
  // 存储接口由外部传入，之后由界面通过它保存和恢复歌单。
  public MusicPanel(WavPlayer player, MusicTrack builtInTrack, PlaylistStorage storage) {
    setLayout(new BorderLayout(8, 8));
    currentTrack = builtInTrack;

    JLabel selectedFileLabel = new JLabel("Select a track and press Play.");

    // DefaultListModel 保存曲目对象。JList 根据模型显示曲目，导入时更新模型即可。
    DefaultListModel<MusicTrack> tracks = new DefaultListModel<>();
    tracks.addElement(builtInTrack);

    // JList 默认调用 MusicTrack.toString()，所以列表显示曲名，音频位置留在对象里。
    JList<MusicTrack> playlist = new JList<>(tracks);
    playlist.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    playlist.setSelectedIndex(0);

    // 保存所有已导入路径，包括本次暂时找不到的文件，避免下次保存时丢失记录。
    List<String> importedPaths = new ArrayList<>();
    boolean[] canSave = {true};

    // 启动时先读取保存的数据。第一行记录选择，后面的每一行记录本地 WAV 路径。
    try {
      List<String> savedLines = storage.loadPlaylist();
      String selectedTrack = savedLines.get(0);
      importedPaths.addAll(savedLines.subList(1, savedLines.size()));
      int missingCount = 0;

      for (int i = 1; i < savedLines.size(); i++) {
        File file = new File(savedLines.get(i));

        // 原文件被移动或删除时跳过它，其余曲目仍可恢复。
        if (!file.isFile()) {
          missingCount++;
          continue;
        }

        MusicTrack track = new MusicTrack(file.getName(), file.toURI().toURL(), false);
        tracks.addElement(track);

        // 与保存的路径一致时恢复选择。其他情况保留默认的内置曲目。
        if (file.getAbsolutePath().equals(selectedTrack)) {
          playlist.setSelectedIndex(tracks.getSize() - 1);
        }
      }

      if (missingCount > 0) {
        selectedFileLabel.setText(missingCount + " saved file(s) could not be found.");
      }
    } catch (IOException e) {
      // 未能读取原歌单时禁止覆盖它，避免用不完整的数据覆盖已有记录。
      canSave[0] = false;
      selectedFileLabel.setText("Could not load saved playlist; saving is disabled.");
    }

    // 用户完成选择后保存：内置曲目用 BUILT_IN，本地曲目保存绝对路径。
    // 监听器在恢复完成后才注册，避免启动过程中覆盖原来的歌单。
    playlist.addListSelectionListener(event -> {
      if (event.getValueIsAdjusting() || playlist.getSelectedValue() == null) {
        return;
      }
      if (!canSave[0]) {
        selectedFileLabel.setText("Could not load saved playlist; saving is disabled.");
        return;
      }

      MusicTrack selected = playlist.getSelectedValue();
      try {
        String selectedPath = "BUILT_IN";
        if (!selected.isBuiltIn()) {
          selectedPath = new File(selected.getSource().toURI()).getAbsolutePath();
        }
        storage.savePlaylist(selectedPath, importedPaths);
      } catch (IOException | URISyntaxException | IllegalArgumentException e) {
        selectedFileLabel.setText("Could not save playlist.");
      }
    });

    JButton playButton = new JButton("Play");
    playButton.addActionListener(event -> {
      MusicTrack selectedTrack = playlist.getSelectedValue();
      if (selectedTrack == null) {
        return;
      }

      try {
        // 选中另一首歌或歌曲已播完时，从头播放选中的曲目。
        if (selectedTrack != currentTrack || player.isAtEnd()) {
          player.play(selectedTrack.getSource());
          currentTrack = selectedTrack;
        } else if (player.isPlaying()) {
          // 暂停会保留当前位置，下一次点击可以继续。
          player.pause();
          playButton.setText("Play");
          selectedFileLabel.setText("Paused: " + currentTrack.getName());
          return;
        } else {
          player.resume();
        }
        playButton.setText("Pause");
        selectedFileLabel.setText("Playing: " + currentTrack.getName());
      } catch (IOException | UnsupportedAudioFileException | LineUnavailableException
               | IllegalArgumentException e) {
        selectedFileLabel.setText("Could not play: " + selectedTrack.getName());
      }
    });

    // 音乐播放到末尾时，Clip 会停止。定时检查并在 Swing 线程更新按钮文字。
    new javax.swing.Timer(250, event -> {
      if (!player.isPlaying()) {
        playButton.setText("Play");
      }
    }).start();

    JButton addWavButton = new JButton("Add Local WAV");

    // 注册点击监听器。用户点击 Add Local WAV 时，才执行下面的选择和导入流程。
    addWavButton.addActionListener(event -> {
      JFileChooser chooser = new JFileChooser();
      // 选择器按副档名筛选，并隐藏「所有文件」选项。实际文件格式要在选中后检查。
      chooser.setFileFilter(new FileNameExtensionFilter("WAV audio (*.wav)", "wav"));
      chooser.setAcceptAllFileFilterUsed(false);

      // 以当前面板为父组件打开对话框。只有确认选择才处理文件，取消时保留现有歌单。
      if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
        File file = chooser.getSelectedFile();

        try {
          // 读取音频格式信息，并检查 Java Sound 是否将文件识别为 WAV。
          // 这一步只验证文件类型。能否播放要等实际打开 Clip 时确认。
          AudioFileFormat format = AudioSystem.getAudioFileFormat(file);
          if (!AudioFileFormat.Type.WAVE.equals(format.getType())) {
            selectedFileLabel.setText("Please choose a WAV file.");
            // 提前结束本次按钮事件，避免把格式不符的文件加入歌单。
            return;
          }

          // 本地文件也转成 URL，方便播放器使用和内置曲目相同的读取流程。
          MusicTrack importedTrack = new MusicTrack(file.getName(), file.toURI().toURL(), false);
          // 先记下路径，再选中新曲目。选择事件会保存新歌单和选中项。
          importedPaths.add(file.getAbsolutePath());
          tracks.addElement(importedTrack);
          selectedFileLabel.setText("Added: " + file.getName());

          // 新曲目追加到末尾，选中它并滚动到可见位置，等待用户点击 Play。
          int importedIndex = tracks.getSize() - 1;
          playlist.setSelectedIndex(importedIndex);
          playlist.ensureIndexIsVisible(importedIndex);
        } catch (IOException | UnsupportedAudioFileException e) {
          // 文件读取失败或格式无法识别时，只更新提示，已加入的项目会保留。
          selectedFileLabel.setText("Could not open: " + file.getName());
        }
      }
    });

    // 播放按钮放在同一排，导入按钮放在上面，状态提示放在下面。
    // 上一首和下一首按歌单中的索引切换，到达边界时保持当前曲目。
    JButton previousButton = new JButton("Previous");
    previousButton.addActionListener(event -> {
      int index = playlist.getSelectedIndex();
      if (index > 0) {
        playlist.setSelectedIndex(index - 1);
        // 如果切回当前已加载的曲目，直接从头播放，避免误触发暂停。
        if (playlist.getSelectedValue() == currentTrack) {
          player.play();
          playButton.setText("Pause");
          selectedFileLabel.setText("Playing: " + currentTrack.getName());
        } else {
          playButton.doClick();
        }
      }
    });

    JButton nextButton = new JButton("Next");
    nextButton.addActionListener(event -> {
      int index = playlist.getSelectedIndex();
      if (index >= 0 && index < tracks.getSize() - 1) {
        playlist.setSelectedIndex(index + 1);
        // 如果切回当前已加载的曲目，直接从头播放，避免误触发暂停。
        if (playlist.getSelectedValue() == currentTrack) {
          player.play();
          playButton.setText("Pause");
          selectedFileLabel.setText("Playing: " + currentTrack.getName());
        } else {
          playButton.doClick();
        }
      }
    });

    JPanel playbackControls = new JPanel();
    playbackControls.add(previousButton);
    playbackControls.add(playButton);
    playbackControls.add(nextButton);

    JPanel footer = new JPanel(new BorderLayout());
    footer.add(addWavButton, BorderLayout.NORTH);
    footer.add(playbackControls, BorderLayout.CENTER);
    footer.add(selectedFileLabel, BorderLayout.SOUTH);

    // 歌单占中间的可用空间，曲目多时通过 JScrollPane 滚动。
    add(new JLabel("My Playlist"), BorderLayout.NORTH);
    add(new JScrollPane(playlist), BorderLayout.CENTER);
    add(footer, BorderLayout.SOUTH);
  }
  
}
