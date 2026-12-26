package wattshare.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import wattshare.dao.*;
import wattshare.model.*;

public class UsageController {
    @FXML private TextField searchField, quantityField;
    @FXML private DatePicker fromPicker, toPicker, datePicker;
    @FXML private ComboBox<Resident> residentBox;
    @FXML private ComboBox<Appliance> applianceBox;
    @FXML private TableView<UsageLog> table;
    @FXML private TableColumn<UsageLog, String> dateColumn, residentColumn,
            applianceColumn, quantityColumn;

    private final UsageLogDao dao = new UsageLogDao();
    private final Map<Integer, String> residentNames = new HashMap<>();
    private final Map<Integer, String> applianceNames = new HashMap<>();

    @FXML
    private void initialize() {
        dateColumn.setCellValueFactory(d -> text(d.getValue().getDate().toString()));
        residentColumn.setCellValueFactory(d -> text(residentNames.getOrDefault(
                d.getValue().getResidentId(), "ID " + d.getValue().getResidentId())));
        applianceColumn.setCellValueFactory(d -> text(applianceNames.getOrDefault(
                d.getValue().getApplianceId(), "ID " + d.getValue().getApplianceId())));
        quantityColumn.setCellValueFactory(d -> text(d.getValue().getQuantity().toPlainString()));

        fromPicker.setValue(LocalDate.now().minusMonths(1).withDayOfMonth(1));
        toPicker.setValue(LocalDate.now());
        datePicker.setValue(LocalDate.now());

        table.getSelectionModel().selectedItemProperty().addListener((o, old, log) -> {
            if (log == null) return;
            residentBox.setValue(residentBox.getItems().stream()
                    .filter(r -> r.getId() == log.getResidentId()).findFirst().orElse(null));
            applianceBox.setValue(applianceBox.getItems().stream()
                    .filter(a -> a.getId() == log.getApplianceId()).findFirst().orElse(null));
            datePicker.setValue(log.getDate());
            quantityField.setText(log.getQuantity().toPlainString());
        });
        search();
    }

    @FXML
    private void search() {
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
            UsageLog old = selected(), changed = fromForm();
            if (old.getResidentId() != changed.getResidentId()
                    || old.getApplianceId() != changed.getApplianceId())
                throw new IllegalStateException("To change resident or appliance, delete and add again");
            dao.update(old.getId(), changed.getDate(), changed.getQuantity());
            refresh();
        });
    }

    @FXML
    private void delete() {
        run(() -> {
            dao.softDelete(selected().getId());
            refresh();
        });
    }

    private UsageLog fromForm() {
        Resident r = residentBox.getValue();
        Appliance a = applianceBox.getValue();
        if (r == null || a == null)
            throw new IllegalArgumentException("Choose a resident and an appliance");
        BigDecimal quantity;
        try {
            quantity = new BigDecimal(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a number for quantity");
        }
        return new UsageLog(a.getId(), r.getId(), datePicker.getValue(), quantity);
    }

    private UsageLog selected() {
        UsageLog log = table.getSelectionModel().getSelectedItem();
        if (log == null) throw new IllegalStateException("Select a log first");
        return log;
    }

    private void refresh() throws Exception {
        if (fromPicker.getValue() == null || toPicker.getValue() == null)
            throw new IllegalArgumentException("Choose both dates");
        var residents = new ResidentDao().search("");
        var appliances = new ApplianceDao().search("");
        residents.forEach(r -> residentNames.put(r.getId(), r.getFullName()));
        appliances.forEach(a -> applianceNames.put(a.getId(), a.getName()));
        residentBox.getItems().setAll(residents);
        applianceBox.getItems().setAll(appliances.stream()
                .filter(a -> a.getAllocationMethod().equals("USAGE_BASED")).toList());
        table.getItems().setAll(dao.search(searchField.getText(),
                fromPicker.getValue(), toPicker.getValue()));
    }

    private static SimpleStringProperty text(String value) {
        return new SimpleStringProperty(value);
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