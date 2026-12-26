package wattshare.controller;

import java.math.BigDecimal;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import wattshare.dao.*;
import wattshare.model.*;

public class ApplianceController {
    @FXML private TextField searchField, nameField, categoryField, rateField, unitField;
    @FXML private ComboBox<String> methodBox, calcBox;
    @FXML private ComboBox<Resident> ownerBox;
    @FXML private TableView<Appliance> table;
    private final ApplianceDao dao = new ApplianceDao();

    @FXML
    private void initialize() {
        methodBox.getItems().addAll("EQUAL", "USAGE_BASED", "INDIVIDUAL");
        calcBox.getItems().addAll("RATED_HOURS", "FIXED_DAILY", "PER_CYCLE");
        ownerBox.setDisable(true);
        methodBox.valueProperty().addListener((o, old, v) -> {
            ownerBox.setDisable(!"INDIVIDUAL".equals(v));
            if (ownerBox.isDisabled()) ownerBox.setValue(null);
        });
        ownerBox.setOnShowing(e -> run(this::loadOwners));
        searchField.textProperty().addListener((o, old, v) -> run(this::refresh));
        table.getSelectionModel().selectedItemProperty().addListener((o, old, a) -> {
            if (a != null) run(() -> show(a));
        });
        run(this::loadOwners);
        run(this::refresh);
    }

    @FXML
    private void add() {
        run(() -> {
            dao.insert(fromForm());
            refresh();
        });
    }

    @FXML
    private void update() {
        run(() -> {
            int id = selected().getId();
            Appliance a = fromForm();
            a.setId(id);
            dao.update(a);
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

    private Appliance fromForm() {
        String method = methodBox.getValue(), calc = calcBox.getValue();
        if (method == null || calc == null)
            throw new IllegalArgumentException("Choose allocation and calculation");
        BigDecimal rate;
        try {
            rate = new BigDecimal(rateField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a number for the rate");
        }
        Resident owner = ownerBox.getValue();
        return new Appliance(nameField.getText(), categoryField.getText(),
                owner == null ? null : owner.getId(), method, calc,
                calc.equals("RATED_HOURS") ? rate : null,
                calc.equals("FIXED_DAILY") ? rate : null,
                calc.equals("PER_CYCLE") ? rate : null,
                unitField.getText());
    }

    private void show(Appliance a) {
        nameField.setText(a.getName());
        categoryField.setText(a.getCategory());
        methodBox.setValue(a.getAllocationMethod());
        calcBox.setValue(a.getCalcMethod());
        unitField.setText(a.getUsageUnit());
        BigDecimal rate = switch (a.getCalcMethod()) {
            case "RATED_HOURS" -> a.getRatedWattage();
            case "FIXED_DAILY" -> a.getDailyKwh();
            default -> a.getKwhPerUnit();
        };
        rateField.setText(rate.toPlainString());
        ownerBox.setValue(ownerBox.getItems().stream()
                .filter(r -> a.getOwnerId() != null && r.getId() == a.getOwnerId())
                .findFirst().orElse(null));
    }

    private void loadOwners() throws Exception {
        ownerBox.getItems().setAll(new ResidentDao().search(""));
    }

    private Appliance selected() {
        Appliance a = table.getSelectionModel().getSelectedItem();
        if (a == null) throw new IllegalStateException("Select an appliance first");
        return a;
    }

    private void refresh() throws Exception {
        table.getItems().setAll(dao.search(searchField.getText()));
    }

    private interface Action { void execute() throws Exception; }

    private void run(Action action) {
        try {
            action.execute();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }
}