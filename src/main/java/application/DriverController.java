package application;
import java.awt.Dimension;
import java.awt.Toolkit;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.Bus;
import model.Driver;

import java.sql.*;

public class DriverController {

    @FXML private TableView<Driver> driverTable;
    @FXML private TableColumn<Driver, String> driverNameCol;
    @FXML private TableColumn<Driver, String> phoneNumberCol;

    @FXML private TableView<Bus> busTable;
    @FXML private TableColumn<Bus, String> busNumberCol;
    @FXML private TableColumn<Bus, String> departureCol;
    @FXML private TableColumn<Bus, String> fromCol;
    @FXML private TableColumn<Bus, String> toCol;
    @FXML private TableColumn<Bus, String> dayCol;

    @FXML private TextField driverNameField;
    @FXML private TextField phoneNumberField;
    @FXML private TextField searchField;
    @FXML private Label statusLabel;

    private final ObservableList<Driver> driverList = FXCollections.observableArrayList();
    private final ObservableList<Bus> busList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Initialize driver table columns
        driverNameCol.setCellValueFactory(new PropertyValueFactory<>("driverName"));
        phoneNumberCol.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));

        // Initialize bus table columns
        busNumberCol.setCellValueFactory(new PropertyValueFactory<>("busNumber"));
        departureCol.setCellValueFactory(new PropertyValueFactory<>("departureTime"));
        fromCol.setCellValueFactory(new PropertyValueFactory<>("fromPlace"));
        toCol.setCellValueFactory(new PropertyValueFactory<>("toPlace"));
        dayCol.setCellValueFactory(new PropertyValueFactory<>("dayType"));

        loadDrivers();
        loadBuses();
        setupSearchFilter();
    }

    private void loadDrivers() {
        driverList.clear();
        try (Connection conn = DBUtil.connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM drivers ORDER BY driver_name")) {

            while (rs.next()) {
                driverList.add(new Driver(
                        rs.getInt("id"),
                        rs.getString("driver_name"),
                        rs.getString("phone_number")
                ));
            }
            driverTable.setItems(driverList);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load drivers: " + e.getMessage());
        }
    }

    private void loadBuses() {
        busList.clear();
        try (Connection conn = DBUtil.connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM buses ORDER BY departure_time")) {

            while (rs.next()) {
                busList.add(new Bus(
                        rs.getInt("id"),
                        rs.getString("bus_number"),
                        rs.getString("departure_time"),
                        rs.getString("from_place"),
                        rs.getString("to_place"),
                        rs.getString("day_type"),
                        rs.getString("trip_for"),
                        rs.getString("driver_name")
                ));
            }
            busTable.setItems(busList);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load buses: " + e.getMessage());
        }
    }

    private void setupSearchFilter() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.isEmpty()) {
                loadDrivers();
            } else {
                driverList.clear();
                try (Connection conn = DBUtil.connect();
                     PreparedStatement ps = conn.prepareStatement(
                             "SELECT * FROM drivers WHERE driver_name LIKE ? OR phone_number LIKE ? ORDER BY driver_name")) {
                    String searchPattern = "%" + newValue + "%";
                    ps.setString(1, searchPattern);
                    ps.setString(2, searchPattern);
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        driverList.add(new Driver(
                                rs.getInt("id"),
                                rs.getString("driver_name"),
                                rs.getString("phone_number")
                        ));
                    }
                    driverTable.setItems(driverList);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    @FXML
    private void handleAddDriver() {
        String name = driverNameField.getText().trim();
        String phone = phoneNumberField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            statusLabel.setText("Please enter both driver name and phone number");
            showAlert(Alert.AlertType.WARNING, "Incomplete Data", "Please enter both driver name and phone number");
            return;
        }

        // Validate phone number
        if (!phone.matches("\\d{11,}")) {
            statusLabel.setText("Please enter a valid phone number (at least 11 digits)");
            showAlert(Alert.AlertType.WARNING, "Invalid Phone Number", "Please enter a valid phone number (at least 11 digits)");
            return;
        }

        try (Connection conn = DBUtil.connect();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO drivers (driver_name, phone_number) VALUES (?,?)")) {
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.executeUpdate();
            driverNameField.clear();
            phoneNumberField.clear();
            statusLabel.setText("✅ Driver added successfully!");
            showAlert(Alert.AlertType.INFORMATION, "Success", "Driver '" + name + "' has been added.");
            loadDrivers();
        } catch (SQLException e) {
            statusLabel.setText("Error adding driver: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to add driver: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRemoveDriver() {
        Driver selected = driverTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Please select a driver to remove");
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a driver to remove");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete driver '" + selected.getDriverName() + "'?\n\nThis action cannot be undone.",
                ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Remove Driver");

        alert.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try (Connection conn = DBUtil.connect();
                     PreparedStatement ps = conn.prepareStatement("DELETE FROM drivers WHERE id=?")) {
                    ps.setInt(1, selected.getId());
                    int rowsAffected = ps.executeUpdate();
                    if (rowsAffected > 0) {
                        statusLabel.setText("✅ Driver removed successfully!");
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Driver '" + selected.getDriverName() + "' has been removed.");
                        loadDrivers();
                    }
                } catch (SQLException e) {
                    statusLabel.setText("Error removing driver: " + e.getMessage());
                    showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to remove driver: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }

    @FXML
    private void handleRefresh() {
        loadDrivers();
        loadBuses();
        searchField.clear();
        statusLabel.setText("✅ Refreshed!");
    }

    @FXML
    private void handleLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to go back to admin panel?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Logout");
        confirm.setHeaderText("Confirm Logout");

        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try {
                    Stage stage = (Stage) driverTable.getScene().getWindow();
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/admin.fxml"));
                    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
                    Scene scene = new Scene(loader.load(), screenSize.getWidth(), screenSize.getHeight());

                    // Try to load CSS
                    try {
                        java.net.URL cssUrl = getClass().getResource("/css/styles.css");
                        if (cssUrl != null) {
                            scene.getStylesheets().add(cssUrl.toExternalForm());
                        }
                    } catch (Exception e) {
                        System.out.println("Could not load CSS: " + e.getMessage());
                    }

                    stage.setScene(scene);
                    stage.setTitle("HSTU Bus Schedule - Admin Panel");
                    stage.setMaximized(true);
                    statusLabel.setText("Logged out successfully!");
                } catch (Exception e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Logout Error", "Failed to logout: " + e.getMessage());
                }
            }
        });
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}