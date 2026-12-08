package interface_adapter.data_access;

import java.io.IOException;

public interface FileAccessInterface {
    GitHubFile readFile(String path);
    void writeFile(String message, GitHubFile githubFile);
}
