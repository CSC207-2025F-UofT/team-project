package entity;

import java.util.ArrayList;
import java.util.List;

/**
 * An entity representing a document. Documents have a name, creator, and list of
 * users that can access it.
 */
public class Document {

    private final String name;
    private final User creator;
    private List<User> accessedBy = new ArrayList<>();
    private List<TextRun> runs = new ArrayList<>();
    private String contents = ""; // edit contents type later if needed
    // Only shared documents have a password; others keep it null.
    private String password;

    /**
     * Creates a new document with the given non-empty name and the user that
     * created it.
     * @param name the name
     * @param creator the creator
     * @throws IllegalArgumentException if the name is empty
     */
    public Document(String name, User creator) {
        if ("".equals(name)) {
            throw new IllegalArgumentException("Document name cannot be empty.");
        }
        this.name = name;
        this.creator = creator;
        if (!creator.getDocumentsCreated().contains(this)) {
            creator.addDocumentCreated(this);
        }
    }

    /**
     * Creates a new document with the given non-empty name, the user that created
     * it, a list of users who can access it, and the contents of the document.
     * @param name the name
     * @param creator the creator
     * @param accessedBy the list of accessors
     * @param contents the contents
     * @throws IllegalArgumentException if the name is empty
     */
    public Document(String name, User creator, List<User> accessedBy, String contents) {
        this(name, creator);
        this.accessedBy = accessedBy;
        this.contents = contents;
        for (User accessedByUser : accessedBy) {
            if (accessedByUser != null && !accessedByUser.getDocumentsAccessed().contains(this)) {
                accessedByUser.addDocumentAccessed(this);
            }
        }
    }

    public Document(String name, User creator, List<User> accessedBy, String contents, List<TextRun> runs) {
        this(name, creator, accessedBy, contents);
        this.runs = new ArrayList<>(runs);
    }

    public Document(String contents, List<TextRun> runs) {
        this("Untitled", null, new ArrayList<>(), contents, runs);
    }

    public String getName() { return name; }

    public User getCreator() { return creator; }

    public String getContents() { return contents; }

    public List<User> getAccessedBy() { return accessedBy; }

    public List<TextRun> getRuns() { return runs; }

    public void addAccessedBy(User user) {
        accessedBy.add(user);
        if (creator != null && !user.getDocumentsAccessed().contains(this)) {
            user.addDocumentAccessed(this);
        }
    }

    public void setContents(String contents) {
        this.contents = contents;
    }

    public String getPassword() { return password; }

    public void setPassword(String password) {
        this.password = password;
    }
}
