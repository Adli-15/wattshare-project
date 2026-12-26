package wattshare.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import wattshare.dao.*;
import wattshare.model.*;

public class UsageController extends BaseController {
    @FXML private TextField searchField, quantityField;
    @FXML private DatePicker fromPicker, toPicker, datePicker;
    @FXML private ComboBox<Resident> residentBox;
    @FXML private ComboBox<Appliance> applianceBox;
    @FXML private Label unitLabel;
    @FXML private TableView<UsageLog> table;
    @FXML private TableColumn<UsageLog, String> dateColumn, residentColumn,
            applianceColumn, quantityColumn, statusColumn;

    private final UsageLogDao dao = new UsageLogDao();
    private final Map<Integer, String> residentNames = new HashMap<>();
    private final Map<Integer, String> applianceNames = new HashMap<>();
    private final Map<Integer, String> units = new HashMap<>();
    private List<Appliance> allAppliances = List.of();

    @FXML
    private void initialize() {
        dateColumn.setCellValueFactory(d -> text(d.getValue().getDate().toString()));
        residentColumn.setCellValueFactory(d -> text(residentNames.get(d.getValue().getResidentId())));
        applianceColumn.setCellValueFactory(d -> text(applianceNames.get(d.getValue().getApplianceId())));
        quantityColumn.setCellValueFactory(d -> text(d.getValue().getQuantity().toPlainString()
                + " " + units.getOrDefault(d.getValue().getApplianceId(), "")));
        statusColumn.setCellValueFactory(d -> text(d.getValue().getStatus()));

        fromPicker.setValue(LocalDate.now().minusMonths(1).withDayOfMonth(1));
        toPicker.setValue(LocalDate.now());
        datePicker.setValue(LocalDate.now());

        residentBox.valueProperty().addListener((o, old, r) -> filterAppliances());
        applianceBox.valueProperty().addListener((o, old, a) ->
                unitLabel.setText(a == null ? "" : a.getUnit()));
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
                throw new IllegalStateException(
                        "To change resident or appliance, deactivate and add again");
            dao.update(old.getId(), changed.getDate(), changed.getQuantity());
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
        new ResidentDao().searchAll("").forEach(r -> residentNames.put(r.getId(), r.getFullName()));
        var appliances = new ApplianceDao().searchAll("");
        appliances.forEach(a -> {
            applianceNames.put(a.getId(), a.getName());
            units.put(a.getId(), a.getUnit());
        });
        allAppliances = appliances.stream().filter(Appliance::isActive).toList();
        residentBox.getItems().setAll(new ResidentDao().search(""));
        filterAppliances();
        table.getItems().setAll(dao.search(searchField.getText(),
                fromPicker.getValue(), toPicker.getValue()));
    }

    private void filterAppliances() {
        Resident r = residentBox.getValue();
        applianceBox.setValue(null);
        applianceBox.getItems().setAll(allAppliances.stream()
                .filter(a -> a.getAllocationMethod().equals("USAGE_BASED")
                        || (r != null && a.getOwnerId() != null && a.getOwnerId() == r.getId()
                                && !a.getCalcMethod().equals("FIXED_DAILY")))
                .toList());
    }

    private static SimpleStringProperty text(String value) {
        return new SimpleStringProperty(value);
    }
}