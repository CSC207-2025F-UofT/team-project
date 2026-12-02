package view;

import interface_adapter.music.MusicController;
import interface_adapter.music.MusicViewModel;
import use_case.music.MusicInputData;
import java.awt.BorderLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Displays music state and forwards user actions to the controller. */
public class MusicPanel extends JPanel implements AutoCloseable {
  private static final long serialVersionUID = 1L;
  private final MusicController controller;
  private final MusicViewModel viewModel;
  private final DefaultListModel<String> tracks = new DefaultListModel<>();
  private final JList<String> playlist = new JList<>(tracks);
  private final JButton playButton = new JButton("Play");
  private final JLabel status = new JLabel();
  private final Timer refreshTimer;
  private boolean updating;

  public MusicPanel(MusicController controller, MusicViewModel viewModel) {
    this.controller = controller;
    this.viewModel = viewModel;
    setLayout(new BorderLayout(8, 8));
    playlist.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    playlist.addListSelectionListener(event -> {
      if (!updating && !event.getValueIsAdjusting() && playlist.getSelectedIndex() >= 0) {
        send(MusicInputData.Action.SELECT, playlist.getSelectedIndex(), null);
      }
    });

    JButton add = new JButton("Add Local WAV");
    add.addActionListener(event -> {
      JFileChooser chooser = new JFileChooser();
      chooser.setFileFilter(new FileNameExtensionFilter("WAV audio (*.wav)", "wav"));
      chooser.setAcceptAllFileFilterUsed(false);
      if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
        send(MusicInputData.Action.ADD, -1, chooser.getSelectedFile().getAbsolutePath());
      }
    });
    JButton previous = new JButton("Previous");
    previous.addActionListener(event -> send(MusicInputData.Action.PREVIOUS, -1, null));
    playButton.addActionListener(event -> send(MusicInputData.Action.PLAY_PAUSE, -1, null));
    JButton next = new JButton("Next");
    next.addActionListener(event -> send(MusicInputData.Action.NEXT, -1, null));

    JPanel controls = new JPanel();
    controls.add(previous);
    controls.add(playButton);
    controls.add(next);
    JPanel footer = new JPanel(new BorderLayout());
    footer.add(add, BorderLayout.NORTH);
    footer.add(controls, BorderLayout.CENTER);
    footer.add(status, BorderLayout.SOUTH);
    add(new JLabel("My Playlist"), BorderLayout.NORTH);
    add(new JScrollPane(playlist), BorderLayout.CENTER);
    add(footer, BorderLayout.SOUTH);

    viewModel.setListener(this::refresh);
    send(MusicInputData.Action.LOAD, -1, null);
    refreshTimer = new Timer(250, event -> send(MusicInputData.Action.REFRESH, -1, null));
    refreshTimer.start();
  }

  @Override
  public void close() {
    refreshTimer.stop();
    viewModel.setListener(null);
  }

  private void send(MusicInputData.Action action, int index, String path) {
    controller.execute(action, index, path);
  }

  private void refresh() {
    updating = true;
    try {
      java.util.List<String> names = viewModel.getTracks();
      boolean changed = tracks.size() != names.size();
      if (!changed) {
        for (int i = 0; i < names.size(); i++) {
          if (!names.get(i).equals(tracks.get(i))) {
            changed = true;
            break;
          }
        }
      }
      if (changed) {
        tracks.clear();
        for (String name : names) {
          tracks.addElement(name);
        }
      }
      if (playlist.getSelectedIndex() != viewModel.getSelectedIndex()) {
        playlist.setSelectedIndex(viewModel.getSelectedIndex());
        playlist.ensureIndexIsVisible(viewModel.getSelectedIndex());
      }
      playButton.setText(viewModel.isPlaying() ? "Pause" : "Play");
      status.setText(viewModel.displayMessage());
    } finally {
      updating = false;
    }
  }
}
