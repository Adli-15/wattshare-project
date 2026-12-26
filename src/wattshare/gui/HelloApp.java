package wattshare.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        stage.setTitle("WattShare");
        stage.setScene(new Scene(FXMLLoader.load(
                getClass().getResource("/wattshare/view/main.fxml")), 700, 500));
        stage.show();
    }
}