package view;

import app.CommentsModule;
import data_access.FileCommentDataAccessObject;
import entity.CommentVisibility;
import interface_adapter.comments.PaperDetails;
import java.awt.Component;
import java.awt.Container;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommentsViewTest {
    @TempDir
    Path directory;
    private final AtomicReference<String> user = new AtomicReference<>("Alice");
    private final AtomicBoolean confirm = new AtomicBoolean(true);
    private CommentsView view;
    private FileCommentDataAccessObject comments;

    private static final PaperDetails FIRST = new PaperDetails("https://example.org/one", "First paper", "Abstract");
    private static final PaperDetails SECOND = new PaperDetails("https://example.org/two", "Second paper", "Abstract");

    private void open(PaperDetails paper) throws Exception {
        ui(() -> view = CommentsModule.create(comments, user::get, paper, message -> confirm.get()));
    }

    private void setup() throws Exception {
        comments = new FileCommentDataAccessObject(directory.resolve("comments.json"));
        open(FIRST);
    }

    @Test
    void longPaperTitleWrapsWithinTheUsualDialogWidth() throws Exception {
        setup();
        String longTitle = "A longitudinal comparison of research methods across institutions, cohorts, "
                + "and publication years: a systematic review of regional differences in data collection, "
                + "replication, and interpretation of results";
        ui(() -> {
            int usualWidth = new JOptionPane(view, JOptionPane.PLAIN_MESSAGE).getPreferredSize().width;
            view = CommentsModule.create(comments, user::get,
                    new PaperDetails(FIRST.getId(), longTitle, FIRST.getAbstractText()), message -> true);
            JOptionPane dialog = new JOptionPane(view, JOptionPane.PLAIN_MESSAGE);
            assertEquals(usualWidth, dialog.getPreferredSize().width);
            dialog.addNotify();
            try {
                dialog.setSize(dialog.getPreferredSize());
                dialog.validate();
                JTextArea title = (JTextArea) find("comments.paper");
                assertEquals(longTitle, title.getText());
                assertFalse(title.isEditable());
                var first = assertDoesNotThrow(() -> title.modelToView2D(0));
                var last = assertDoesNotThrow(() -> title.modelToView2D(longTitle.length() - 1));
                assertTrue(last.getY() > first.getY(), "The title should occupy more than one line");
                assertTrue(last.getMaxY() <= title.getHeight(), "The last line should be reachable");
            } finally {
                dialog.removeNotify();
            }
        });
    }

    @Test
    void addEditDeleteAndPaperIsolationWorkThroughTheButtons() throws Exception {
        setup();
        write("My first finding.");
        click("add");
        ui(() -> {
            assertEquals(1, rows().getModel().getSize());
            assertEquals("My first finding.", text().getText());
            assertTrue(button("edit").isEnabled());
        });
        write("A revised finding.");
        click("edit");
        assertEquals("A revised finding.", comments.findByPaper(FIRST.getId()).get(0).getText());
        open(SECOND);
        ui(() -> assertEquals(0, rows().getModel().getSize()));
        open(FIRST);
        ui(() -> rows().setSelectedIndex(0));
        confirm.set(false);
        click("delete");
        assertEquals(1, comments.findByPaper(FIRST.getId()).size());
        confirm.set(true);
        click("delete");
        assertTrue(comments.findByPaper(FIRST.getId()).isEmpty());
        assertTrue(new FileCommentDataAccessObject(directory.resolve("comments.json"))
                .findByPaper(FIRST.getId()).isEmpty());
    }

    @Test
    void twoUsersHaveSeparatePrivateNotesButCanReadSharedComments() throws Exception {
        setup();
        write("Alice's private note.");
        click("add");
        mode(CommentVisibility.SHARED);
        ui(() -> assertEquals(0, rows().getModel().getSize()));
        write("Alice's shared comment.");
        click("add");

        switchUser("Bob");
        ui(() -> assertEquals(0, rows().getModel().getSize()));
        write("Bob's private note.");
        click("add");
        mode(CommentVisibility.SHARED);
        ui(() -> {
            assertEquals(1, rows().getModel().getSize());
            rows().setSelectedIndex(0);
            assertFalse(button("edit").isEnabled());
            assertFalse(button("delete").isEnabled());
            assertFalse(text().isEditable());
            assertEquals("Alice's shared comment.", text().getText());
        });
        click("new");
        write("Bob's shared response.");
        click("add");
        ui(() -> assertEquals(2, rows().getModel().getSize()));
        switchUser(null);
        ui(() -> {
            assertEquals(0, rows().getModel().getSize());
            assertEquals("", text().getText());
            assertFalse(button("add").isEnabled());
            assertFalse(button("delete").isEnabled());
        });
        switchUser("Alice");
        ui(() -> {
            assertEquals(1, rows().getModel().getSize());
            rows().setSelectedIndex(0);
            assertEquals("Alice's private note.", text().getText());
        });
    }

    @Test
    void cancellingAContextSwitchPreservesTheDraft() throws Exception {
        setup();
        write("An unsaved draft.");
        confirm.set(false);
        mode(CommentVisibility.SHARED);
        ui(() -> {
            assertEquals(CommentVisibility.PRIVATE, ((JComboBox<?>) find("comments.visibility")).getSelectedItem());
            assertEquals("An unsaved draft.", text().getText());
        });
        assertTrue(comments.findByPaper(FIRST.getId()).isEmpty());
        confirm.set(true);
        mode(CommentVisibility.SHARED);
        ui(() -> assertEquals("", text().getText()));
    }

    @Test
    void emptyInputReportsAnErrorWithoutCreatingAComment() throws Exception {
        setup();
        click("add");
        ui(() -> assertTrue(((JLabel) find("comments.status")).getText().contains("Write a comment")));
        assertTrue(comments.findByPaper(FIRST.getId()).isEmpty());
    }

    @Test
    void aStaleWindowCannotSaveAPrivateDraftUnderTheNextAccount() throws Exception {
        setup();
        write("Private to Alice.");
        user.set("Bob");
        click("add");
        ui(() -> {
            assertFalse(button("add").isEnabled());
            assertEquals("", text().getText());
            assertEquals(0, rows().getModel().getSize());
        });
        assertTrue(comments.findByPaper(FIRST.getId()).isEmpty());
    }

    @Test
    void staleEditorCannotOverwriteOrDeleteALaterEdit() throws Exception {
        setup();
        write("First revision");
        click("add");
        var secondWindow = new FileCommentDataAccessObject(directory.resolve("comments.json"));
        var previous = secondWindow.findByPaper(FIRST.getId()).get(0);
        secondWindow.update(previous, "Second revision", previous.getUpdatedAt().plusSeconds(1));

        write("Stale revision");
        click("edit");
        ui(() -> {
            assertTrue(((JLabel) find("comments.status")).getText().contains("Refresh"));
            assertEquals("Stale revision", text().getText());
        });
        click("delete");
        assertEquals("Second revision", comments.findById(previous.getId()).getText());
    }

    private void switchUser(String name) throws Exception {
        user.set(name);
        open(FIRST);
    }

    private void mode(CommentVisibility value) throws Exception {
        ui(() -> ((JComboBox<?>) find("comments.visibility")).setSelectedItem(value));
    }

    private void write(String value) throws Exception {
        ui(() -> text().setText(value));
    }

    private void click(String name) throws Exception {
        ui(() -> {
            assertTrue(button(name).isEnabled(), name + " should be enabled");
            button(name).doClick();
        });
    }

    private JButton button(String name) {
        return (JButton) find("comments." + name);
    }

    private JTextArea text() {
        return (JTextArea) find("comments.text");
    }

    private JList<?> rows() {
        return (JList<?>) find("comments.list");
    }

    private Component find(String name) {
        Component result = find(view, name);
        assertNotNull(result, name);
        return result;
    }

    private Component find(Component parent, String name) {
        if (name.equals(parent.getName())) {
            return parent;
        }
        if (parent instanceof Container) {
            for (Component child : ((Container) parent).getComponents()) {
                Component result = find(child, name);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    private void ui(Runnable runnable) throws Exception {
        SwingUtilities.invokeAndWait(runnable);
    }
}
