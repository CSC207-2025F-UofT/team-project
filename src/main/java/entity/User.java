package entity;

/** A User of LinkedOut. */
public class User {
  public static final int EXP_PER_LEVEL = 300;

  private final String username;

  private String profilePicturePath;

  private int exp;

  private final String password; //note: future could add change password feature

  /** Creates a new user with no profile picture and 0 EXP. */
  public User(String username, String password) {
    this(username, null, 0, password);
  }

  /** Recreates a saved user with valid username, password, EXP, and a profile picture. */
  public User(String username, String profilePicturePath, int exp, String password) {
    if (username == null || username.isBlank()) {
      throw new IllegalArgumentException("Username cannot be blank");
    }
    if (password == null || password.isBlank()) {
      throw new IllegalArgumentException("Password cannot be blank");
    }
    if (exp < 0) {
      throw new IllegalArgumentException("Exp cannot be negative");
    }
    this.username = username;
    this.profilePicturePath = profilePicturePath;
    this.exp = exp;
    this.password = password;
  }

  public String getUsername() {
    return username;
  }

  public String getProfilePicturePath() {
    return profilePicturePath;
  }

  public int getExp() {
    return exp;
  }

  public String getPassword() {
    return password;
  }

  /**
   * Adds the EXP earned from a quest to this user's total.
   *
   * @param expPerQuest the EXP to add; must be positive
   * @throws IllegalArgumentException if expPerQuest is zero or negative
   */
  public void addExp(int expPerQuest) {
    if (expPerQuest <= 0) {
      throw new IllegalArgumentException("addExp must be positive");
    }
    exp += expPerQuest;
  }

  /** Returns the user's level, starting at 1 and going up every EXP_PER_LEVEL EXP. */
  public int getLevel() {
    int level;
    level = exp / EXP_PER_LEVEL + 1;
    return level; // levels start at 1
  }

  /** Returns how much more EXP the user needs to reach the next level. */
  public int getExpToNextLevel() {
    int remainingExp;
    remainingExp = exp % EXP_PER_LEVEL;
    return EXP_PER_LEVEL - remainingExp;
  }

  public void setProfilePicturePath(String path) {
    this.profilePicturePath = path;
  }
}
