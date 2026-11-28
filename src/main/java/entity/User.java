package entity;

import java.util.ArrayList;
import java.util.List;

/**
 * An entity representing a user. Users have a username, password, list of documents
 * they created, and list of documents they have access to.
 */
public class User {

    private final String name;
    private final String password;
    private List<Document> documentsCreated = new ArrayList<>();
    private List<Document> documentsAccessed = new ArrayList<>();

    /**
     * Creates a new user with the given non-empty name and no password.
     * @param name the username
     * @throws IllegalArgumentException if the name is empty
     */
    public User(String name) {
        this(name, null);
    }

    public User(String name, String password) {
        if ("".equals(name)) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if ("".equals(password)) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        this.name = name;
        this.password = password;
    }

    /**
     * Creates a new user with the given non-empty name, no password, list of documents
     * created, and list of documents accessed.
     * @param name the username
     * @param documentsCreated the list of documents created
     * @param documentsAccessed the list of documents accessed
     * @throws IllegalArgumentException if the name is empty
     */
    public User(String name, List<Document> documentsCreated, List<Document> documentsAccessed) {
        this(name, null, documentsCreated, documentsAccessed);
    }

    public User(String name, String password, List<Document> documentsCreated,
                List<Document> documentsAccessed) {
        this(name, password);
        this.documentsCreated = documentsCreated;
        this.documentsAccessed = documentsAccessed;
        for (Document documentAccessed : documentsAccessed) {
            if (!documentAccessed.getAccessedBy().contains(this)) {
                documentAccessed.addAccessedBy(this);
            }
        }
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public List<Document> getDocumentsCreated() { return documentsCreated; }

    public List<Document> getDocumentsAccessed() { return documentsAccessed; }

    public void addDocumentCreated(Document document) {
        if (!documentsCreated.contains(document)) {
            documentsCreated.add(document);
        }
    }

    public void addDocumentAccessed(Document document) {
        if (!documentsAccessed.contains(document)) {
            documentsAccessed.add(document);
        }
        if (!document.getAccessedBy().contains(this)) {
            document.addAccessedBy(this);
        }
    }

}