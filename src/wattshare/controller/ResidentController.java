package wattshare.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import wattshare.dao.ResidentDao;
import wattshare.model.Resident;

public class ResidentController extends BaseController {
    @FXML private TextField searchField, nameField, roomField;
    @FXML private TableView<Resident> table;
    private final ResidentDao dao = new ResidentDao();

    @FXML
    private void initialize() {
        searchField.textProperty().addListener((o, old, text) -> run(this::refresh));
        table.getSelectionModel().selectedItemProperty().addListener((o, old, r) -> {
            if (r == null) return;
            nameField.setText(r.getFullName());
            roomField.setText(r.getRoomNumber());
        });
        run(this::refresh);
    }

    @FXML
    private void add() {
        run(() -> {
            dao.insert(new Resident(nameField.getText(), roomField.getText()));
            refresh();
        });
    }

    @FXML
    private void update() {
        run(() -> {
            Resident r = selected();
            r.setFullName(nameField.getText());
            r.setRoomNumber(roomField.getText());
            dao.update(r);
            refresh();
        });
    }

    @FXML
    private void deactivate() {
        run(() -> {
            dao.deactivate(selected().getId());
            refresh();
        });
    }

    @FXML
    private void activate() {
        run(() -> {
            dao.activate(selected().getId());
            refresh();
        });
    }

    private Resident selected() {
        Resident r = table.getSelectionModel().getSelectedItem();
        if (r == null) throw new IllegalStateException("Select a resident first");
        return r;
    }

    private void refresh() throws Exception {
        table.getItems().setAll(dao.searchAll(searchField.getText()));
    }
}