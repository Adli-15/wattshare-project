package wattshare.controller;

import java.math.BigDecimal;
import java.nio.file.Path;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import wattshare.dao.ApplianceDao;
import wattshare.dao.BillDao;
import wattshare.dao.ResidentDao;
import wattshare.model.Appliance;
import wattshare.model.BillPeriod;
import wattshare.model.Resident;
import wattshare.service.BillingService;
import wattshare.service.PdfStatementGenerator;

public class BillingController {
    @FXML private DatePicker startPicker, endPicker;
    @FXML private VBox residentBox;
    @FXML private ComboBox<BillPeriod> periodBox;
    @FXML private ComboBox<Appliance> applianceBox;
    @FXML private TextField kwhField, amountField, quantityField;
    @FXML private ListView<String> resultList;
    @FXML private Label statusLabel;
    private final BillDao bills = new BillDao();
    private final BillingService service = new BillingService();

    @FXML
    private void initialize() {
        periodBox.valueProperty().addListener((o, old, p) -> {
            if (p != null) run(() -> show(p.id()));
        });
        refresh();
    }

    @FXML
    private void refresh() {
        run(() -> {
        	residentBox.getChildren().clear();
        	for (Resident r : new ResidentDao().search("")) {
        	    CheckBox box = new CheckBox(r.getFullName());
        	    box.setUserData(r.getId());
        	    box.setSelected(true);
        	    residentBox.getChildren().add(box);
        	}
            applianceBox.getItems().setAll(new ApplianceDao().search("").stream()
                    .filter(a -> !a.getCalcMethod().equals("FIXED_DAILY")
                            && !(a.getCalcMethod().equals("PER_CYCLE")
                                    && a.getAllocationMethod().equals("USAGE_BASED")))
                    .toList());
            periodBox.getItems().setAll(bills.periods());
        });
    }

    @FXML
    private void create() {
        run(() -> {
        	var ids = residentBox.getChildren().stream()
        	        .map(node -> (CheckBox) node)
        	        .filter(CheckBox::isSelected)
        	        .map(box -> (Integer) box.getUserData())
        	        .toList();
            var start = startPicker.getValue();
            var end = endPicker.getValue();
            if (start == null || end == null || end.isBefore(start) || ids.isEmpty())
                throw new IllegalArgumentException("Choose valid dates and at least one resident");
            bills.create(start, end, ids);
            periodBox.getItems().setAll(bills.periods());
        });
    }

    @FXML
    private void saveBill() {
        run(() -> {
            BigDecimal kwh = number(kwhField), amount = number(amountField);
            if (kwh.signum() <= 0 || amount.signum() < 0 || amount.scale() > 2)
                throw new IllegalArgumentException("Check the kWh and amount (2 decimals max)");
            int id = selectedId();
            bills.setBill(id, kwh, amount);
            show(id);
        });
    }

    @FXML
    private void saveQuantity() {
        run(() -> {
            Appliance a = applianceBox.getValue();
            if (a == null) throw new IllegalArgumentException("Choose an appliance");
            int id = selectedId();
            bills.setEnergy(id, a.getId(), number(quantityField));
            show(id);
        });
    }

    @FXML
    private void calculate() {
        run(() -> {
            int id = selectedId();
            var outcome = service.calculate(id);
            show(id);
            if (outcome.needsReview())
                new Alert(Alert.AlertType.WARNING,
                        "Estimate and TNB reading differ by over 15%. Please review.").showAndWait();
        });
    }

    @FXML
    private void finalizeBill() {
        run(() -> {
            int id = selectedId();
            var outcome = service.calculate(id); // never finalize stale figures
            show(id);
            String warning = outcome.needsReview() ? "Difference is over 15%. " : "";
            var choice = new Alert(Alert.AlertType.CONFIRMATION,
                    warning + "Finalize? This cannot be undone here.").showAndWait();
            if (choice.orElse(ButtonType.CANCEL) == ButtonType.OK) {
                bills.markFinalized(id);
                show(id);
            }
        });
    }

    private void show(int id) throws Exception {
        BillPeriod p = bills.find(id);
        kwhField.setText(p.actualKwh() == null ? "" : p.actualKwh().toPlainString());
        amountField.setText(p.totalAmount() == null ? "" : p.totalAmount().toPlainString());
        String status = bills.status(id);
        statusLabel.setText(status.equals("OPEN") ? "OPEN (calculate to update)" : status);
        resultList.getItems().setAll(bills.results(id));
    }

    private int selectedId() {
        if (periodBox.getValue() == null) throw new IllegalStateException("Choose a period");
        return periodBox.getValue().id();
    }

    private BigDecimal number(TextField field) {
        try {
            BigDecimal value = new BigDecimal(field.getText().trim());
            if (value.signum() < 0) throw new IllegalArgumentException("No negative numbers");
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a number");
        }
    }

    private interface Action { void execute() throws Exception; }

    private void run(Action action) {
        try {
            action.execute();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }
    @FXML
    private void deletePeriod() {
        run(() -> {
            int id = selectedId();
            var choice = new Alert(Alert.AlertType.CONFIRMATION, "Delete this period?").showAndWait();
            if (choice.orElse(ButtonType.CANCEL) != ButtonType.OK) return;
            bills.delete(id);
            periodBox.setValue(null);
            periodBox.getItems().setAll(bills.periods());
            kwhField.clear();
            amountField.clear();
            resultList.getItems().clear();
            statusLabel.setText("");
        });
    }
    @FXML
    private void exportPdf() {
        run(() -> {
            int id = selectedId();
            String status = bills.status(id);
            if (status.equals("OPEN")) throw new IllegalStateException("Calculate first");
            var statements = bills.statements(id);
            var generator = new PdfStatementGenerator();
            Path folder = Path.of("statements");
            for (var s : statements)
                generator.write(bills.find(id), s, !status.equals("FINALIZED"), folder);
            new Alert(Alert.AlertType.INFORMATION, statements.size() + " PDFs saved in "
                    + folder.toAbsolutePath()).showAndWait();
        });
    }
    @FXML
    private void showChart() {
        run(() -> {
            int id = selectedId();
            if (bills.status(id).equals("OPEN"))
                throw new IllegalStateException("Calculate first");

            var estimated = new XYChart.Series<String, Number>();
            estimated.setName("Estimated");
            var actual = new XYChart.Series<String, Number>();
            actual.setName("Final");
            bills.comparison(id).forEach((name, kwh) -> {
                estimated.getData().add(new XYChart.Data<>(name, kwh[0]));
                actual.getData().add(new XYChart.Data<>(name, kwh[1]));
            });

            NumberAxis y = new NumberAxis();
            y.setLabel("kWh");
            var chart = new BarChart<String, Number>(new CategoryAxis(), y);
            chart.setTitle("Estimated vs final: " + periodBox.getValue());
            chart.getData().add(estimated);
            chart.getData().add(actual);

            Stage stage = new Stage();
            stage.setTitle("WattShare chart");
            stage.setScene(new Scene(chart, 600, 400));
            stage.show();
        });
    }
}