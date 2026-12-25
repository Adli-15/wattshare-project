package wattshare.view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class HelloApp extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("WattShare");
        stage.setScene(new Scene(new StackPane(new Label("JavaFX works")), 320, 200));
        stage.show();
    }
}
