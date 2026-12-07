package interface_adapter.resume;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** The header of a resume: who the student is and how to reach them. */
public final class ContactInfo {

  private final String fullName;
  private final String email;
  private final String phone;
  private final String location;
  private final String link;

  /**
   * Creates the contact details. Null values are treated as blank.
   *
   * @param fullName the student's full name, shown at the top of the resume
   * @param email an email address
   * @param phone a phone number
   * @param location a city or region
   * @param link a LinkedIn profile, portfolio or personal website
   */
  public ContactInfo(String fullName, String email, String phone, String location, String link) {
    this.fullName = ResumeText.clean(fullName);
    this.email = ResumeText.clean(email);
    this.phone = ResumeText.clean(phone);
    this.location = ResumeText.clean(location);
    this.link = ResumeText.clean(link);
  }

  /** Returns contact details with every field blank. */
  public static ContactInfo empty() {
    return new ContactInfo("", "", "", "", "");
  }

  public String getFullName() {
    return fullName;
  }

  public String getEmail() {
    return email;
  }

  public String getPhone() {
    return phone;
  }

  public String getLocation() {
    return location;
  }

  public String getLink() {
    return link;
  }

  /** Returns the non-blank ways to reach the student, in display order. */
  public List<String> getContactLines() {
    List<String> lines = new ArrayList<>();
    for (String value : List.of(email, phone, location, link)) {
      if (!value.isEmpty()) {
        lines.add(value);
      }
    }
    return lines;
  }

  /** Reports whether every field is blank. */
  public boolean isBlank() {
    return fullName.isEmpty() && getContactLines().isEmpty();
  }

  @Override
  public boolean equals(Object other) {
    if (!(other instanceof ContactInfo)) {
      return false;
    }
    ContactInfo that = (ContactInfo) other;
    return fullName.equals(that.fullName)
        && email.equals(that.email)
        && phone.equals(that.phone)
        && location.equals(that.location)
        && link.equals(that.link);
  }

  @Override
  public int hashCode() {
    return Objects.hash(fullName, email, phone, location, link);
  }
}
