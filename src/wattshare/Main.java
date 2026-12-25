package wattshare;

import javafx.application.Application;
import wattshare.view.HelloApp;

/** Run this class, not HelloApp, so Eclipse can start JavaFX from the classpath. */
public class Main {

    public static void main(String[] args) {
        Application.launch(HelloApp.class, args);
    }
}
