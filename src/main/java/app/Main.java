package app;

import javax.swing.*;
import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        AppBuilder appBuilder = new AppBuilder();
        JFrame application = appBuilder
                .addBookshelfView()
                .addSearchView()
                .addShelvedBookView()
                .addBookDetailsView()
                .addAddBookUseCase()
                .addRemoveBookUseCase()
                .addSearchUseCase()
                .addRateReviewUseCase()
                .addSortBookshelfUseCase()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
