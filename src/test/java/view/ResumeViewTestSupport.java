package view;

import interface_adapter.resume.CertificationEntry;
import interface_adapter.resume.ContactInfo;
import interface_adapter.resume.EducationEntry;
import interface_adapter.resume.ExperienceEntry;
import interface_adapter.resume.ResumeDraft;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.text.JTextComponent;

/** Finds Swing components in the resume screens and builds sample resume data. */
final class ResumeViewTestSupport {

  private ResumeViewTestSupport() {
  }

  static <T> List<T> all(Container root, Class<T> type) {
    List<T> found = new ArrayList<>();
    for (Component child : root.getComponents()) {
      if (type.isInstance(child)) {
        found.add(type.cast(child));
      }
      if (child instanceof Container) {
        found.addAll(all((Container) child, type));
      }
    }
    return found;
  }

  static AbstractButton button(Container root, String text) {
    for (AbstractButton button : all(root, AbstractButton.class)) {
      if (text.equals(button.getText())) {
        return button;
      }
    }
    throw new AssertionError("No button " + text);
  }

  static JTextComponent field(Container root, String name) {
    for (JTextComponent field : all(root, JTextComponent.class)) {
      if (name.equals(field.getName())) {
        return field;
      }
    }
    throw new AssertionError("No field named " + name);
  }

  static String labelText(Container root) {
    StringBuilder text = new StringBuilder();
    for (JLabel label : all(root, JLabel.class)) {
      text.append(label.getText()).append('\n');
    }
    return text.toString();
  }

  static ResumeDraft fullDraft() {
    return new ResumeDraft(
        new ContactInfo("Ann Lee", "ann@example.com", "416-555-0100", "Toronto, ON", "ann.dev"),
        "Curious student.",
        List.of(new ExperienceEntry("Intern", "Acme", "May 2025", "Aug 2025", "Built things")),
        List.of(new EducationEntry("UofT", "BSc, CS", "Sep 2023", "Apr 2027")),
        "Java, SQL",
        List.of(new CertificationEntry("AWS", "Cloud basics", "Jan 2026", "Jan 2029")));
  }
}
