package wattshare.controller;

import javafx.scene.control.Alert;

public abstract class BaseController {
    protected interface Action { void execute() throws Exception; }

    protected void run(Action action) {
        try {
            action.execute();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }
}