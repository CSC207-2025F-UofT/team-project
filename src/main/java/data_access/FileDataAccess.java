
package data_access;

import entity.Document;
import entity.User;

import use_case.create_document.CreationDataAccessInterface;
import use_case.create_shared_document.CreateSharedDocumentDataAccessInterface;
import use_case.join_shared_document.JoinSharedDocumentDataAccessInterface;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.save_document.SavingDataAccessInterface;
import use_case.open_document.OpeningDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

import java.io.*;
import java.util.*;

/**
 * DAO for user and document data implemented using files.
 */
public class FileDataAccess implements CreationDataAccessInterface,
        SavingDataAccessInterface, OpeningDataAccessInterface,
        LoginUserDataAccessInterface, SignupUserDataAccessInterface,
        LogoutUserDataAccessInterface, CreateSharedDocumentDataAccessInterface,
        JoinSharedDocumentDataAccessInterface {

    private static final String DOCUMENT_HEADER =
            "name,createdBy,accessedBy,password,contents";

    // docs.csv files written before shared document passwords were added.
    private static final String OLD_DOCUMENT_HEADER =
            "name,createdBy,accessedBy,contents";

    private static final String USER_HEADER =
            "name,password,documentsCreated,documentsAccessed";

    // users.csv files written before passwords were added; still loaded so they don't break.
    private static final String OLD_USER_HEADER =
            "name,documentsCreated,documentsAccessed";

    private final File documentFile;
    private final File userFile;

    private final Map<String, Document> documents = new HashMap<>();
    private final Map<String, User> accounts = new HashMap<>();

    private String currentUsername;

    /**
     * Constructs this DAO for saving and loading users and documents.
     *
     * @param documentPath path to the documents CSV file
     * @param userPath path to the users CSV file
     */
    public FileDataAccess(String documentPath, String userPath) {
        documentFile = new File(documentPath);
        userFile = new File(userPath);
    }

    /**
     * Loads users and documents from their respective files.
     */
    public void load() {
        loadUsers();
        loadDocuments();
    }

    /**
     * Loads users from the users CSV file.
     */
    private void loadUsers() {
        try {
            if (!userFile.exists() || userFile.length() == 0) {
                saveUsers();
                return;
            }

            try (BufferedReader reader =
                         new BufferedReader(new FileReader(userFile))) {

                String header = reader.readLine();

                boolean hasPasswords = USER_HEADER.equals(header);

                if (!hasPasswords && !OLD_USER_HEADER.equals(header)) {
                    throw new RuntimeException(
                            "Invalid user CSV header: " + header);
                }

                String row;

                while ((row = reader.readLine()) != null) {
                    String[] col = row.split(",", -1);

                    String name = col[0];

                    // An empty password column means the user has no password.
                    String password = hasPasswords && !col[1].isEmpty() ? col[1] : null;

                    User user = new User(
                            name,
                            password,
                            new ArrayList<>(),
                            new ArrayList<>()
                    );

                    accounts.put(name, user);
                }
            }
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Loads documents and establishes user-document relationships.
     */
    private void loadDocuments() {
        try {
            if (!documentFile.exists() || documentFile.length() == 0) {
                saveDocuments();
                return;
            }

            try (BufferedReader reader =
                         new BufferedReader(new FileReader(documentFile))) {

                String header = reader.readLine();

                boolean hasPasswords = DOCUMENT_HEADER.equals(header);

                if (!hasPasswords && !OLD_DOCUMENT_HEADER.equals(header)) {
                    throw new RuntimeException(
                            "Invalid document CSV header: " + header);
                }

                String row;

                while ((row = reader.readLine()) != null) {
                    String[] col = row.split(",", hasPasswords ? 5 : 4);

                    String name = col[0];

                    User creator = accounts.get(col[1]);

                    if (creator == null) {
                        throw new RuntimeException(
                                "Creator not found: " + col[1]);
                    }

                    List<User> accessedBy = new ArrayList<>();

                    if (!col[2].isEmpty()) {
                        for (String username : col[2].split(";")) {
                            User user = accounts.get(username);

                            if (user == null) {
                                throw new RuntimeException(
                                        "User not found: " + username);
                            }

                            accessedBy.add(user);
                        }
                    }

                    int contentsColumn = hasPasswords ? 4 : 3;
                    String contents = col.length > contentsColumn ? col[contentsColumn] : "";

                    Document document = new Document(
                            name, creator, accessedBy, contents);

                    // An empty password column means the document isn't shared.
                    if (hasPasswords && !col[3].isEmpty()) {
                        document.setPassword(col[3]);
                    }

                    documents.put(name, document);

                    creator.addDocumentCreated(document);

                    for (User user : accessedBy) {
                        user.addDocumentAccessed(document);
                    }
                }
            }
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Saves all documents to the documents CSV file.
     */
    private void saveDocuments() {
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(documentFile))) {

            writer.write(DOCUMENT_HEADER);
            writer.newLine();

            for (Document document : documents.values()) {

                StringJoiner accessedBy = new StringJoiner(";");

                for (User user : document.getAccessedBy()) {
                    accessedBy.add(user.getName());
                }

                String password = document.getPassword() == null ? "" : document.getPassword();

                String line = String.format("%s,%s,%s,%s,%s",
                        document.getName(),
                        document.getCreator().getName(),
                        accessedBy,
                        password,
                        document.getContents());

                writer.write(line);
                writer.newLine();
            }

        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Saves all users to the users CSV file.
     */
    private void saveUsers() {
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(userFile))) {

            writer.write(USER_HEADER);
            writer.newLine();

            for (User user : accounts.values()) {

                StringJoiner documentsCreated = new StringJoiner(";");
                for (Document document : user.getDocumentsCreated()) {
                    documentsCreated.add(document.getName());
                }

                StringJoiner documentsAccessed = new StringJoiner(";");
                for (Document document : user.getDocumentsAccessed()) {
                    documentsAccessed.add(document.getName());
                }

                String password = user.getPassword() == null ? "" : user.getPassword();

                String line = String.format("%s,%s,%s,%s",
                        user.getName(),
                        password,
                        documentsCreated,
                        documentsAccessed);

                writer.write(line);
                writer.newLine();
            }

        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Saves a document and its associated users.
     */
    @Override
    public void save(Document document) {
        documents.put(document.getName(), document);

        accounts.put(document.getCreator().getName(),
                document.getCreator());

        for (User user : document.getAccessedBy()) {
            accounts.put(user.getName(), user);
        }

        saveDocuments();
        saveUsers();
    }

    /**
     * Saves a user.
     */
    @Override
    public void save(User user) {
        accounts.put(user.getName(), user);

        saveUsers();
    }

    /**
     * Gets a document by name.
     */
    public Document get(String name) {
        return documents.get(name);
    }

    /**
     * Gets a user by name.
     */
    public User getUser(String name) {
        return accounts.get(name);
    }

    /**
     * Gets the documents a user can access
     */
    public List<String> getAccessibleDocumentNames(String username) {
        User user = accounts.get(username);
        List<String> docsAccessible = new ArrayList<>();
        for (Document doc : user.getDocumentsCreated()) {
            docsAccessible.add(doc.getName());
        }
        for (Document doc : user.getDocumentsAccessed()) {
            docsAccessible.add(doc.getName());
        }
        return docsAccessible;
    }

    /**
     * Checks whether a document exists.
     */
    public boolean existsByName(String name) {
        return documents.containsKey(name);
    }

    /**
     * Checks whether a user exists.
     */
    public boolean userExistsByName(String name) {
        return accounts.containsKey(name);
    }

    @Override
    public void setCurrentUsername(String name) {
        currentUsername = name;
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }
}