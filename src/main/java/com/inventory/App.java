
package com.inventory;

import com.inventory.database.Database;
import com.inventory.ui.Dashboard;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {

        Database.initialize();

        Dashboard dashboard = new Dashboard();
        dashboard.show(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
