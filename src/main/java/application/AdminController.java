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
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.stage.Stage;
import model.Bus;
import model.Driver;
import model.Notification;

import java.sql.*;
import java.util.Optional;

public class AdminController {

    // Bus Management Fields
    @FXML private TableView<Bus> busTable;
    @FXML private TableColumn<Bus, String> busNumberCol;
    @FXML private TableColumn<Bus, String> departureCol;
    @FXML private TableColumn<Bus, String> fromCol;
    @FXML private TableColumn<Bus, String> toCol;
    @FXML private TableColumn<Bus, String> dayCol;
    @FXML private TableColumn<Bus, String> tripForCol;
    @FXML private TableColumn<Bus, String> driverNameCol;

    // Driver Management Fields
    @FXML private TableView<Driver> driverTable;
    @FXML private TableColumn<Driver, String> driverNameTableCol;
    @FXML private TableColumn<Driver, String> driverPhoneCol;
    @FXML private TextField driverSearchField;
    @FXML private TextField driverNameField;
    @FXML private TextField phoneNumberField;
    @FXML private Label driverStatusLabel;

    // Notification Management Fields
    @FXML private TableView<Notification> notificationTable;
    @FXML private TableColumn<Notification, String> notifMessageCol;
    @FXML private TableColumn<Notification, String> notifTypeCol;
    @FXML private TableColumn<Notification, String> notifBusCol;
    @FXML private TableColumn<Notification, String> notifDateCol;

    // Filter Fields
    @FXML private ComboBox<String> dayFilter;
    @FXML private ComboBox<String> tripFilter;
    @FXML private TextField searchField;
    @FXML private TabPane tabPane;

    // Observable Lists
    private final ObservableList<Bus> busList = FXCollections.observableArrayList();
    private final ObservableList<Driver> driverList = FXCollections.observableArrayList();
    private final ObservableList<Notification> notificationList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Initialize Bus Table Columns
        busNumberCol.setCellValueFactory(new PropertyValueFactory<>("busNumber"));
        departureCol.setCellValueFactory(new PropertyValueFactory<>("departureTime"));
        fromCol.setCellValueFactory(new PropertyValueFactory<>("fromPlace"));
        toCol.setCellValueFactory(new PropertyValueFactory<>("toPlace"));
        dayCol.setCellValueFactory(new PropertyValueFactory<>("dayType"));
        tripForCol.setCellValueFactory(new PropertyValueFactory<>("tripFor"));
        driverNameCol.setCellValueFactory(new PropertyValueFactory<>("driverName"));

        // Style tripFor column with badges
        tripForCol.setCellFactory(column -> new TableCell<Bus, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item.toLowerCase()) {
                        case "student":
                            setStyle("-fx-background-color: #e8f6f3; -fx-text-fill: #16a085; -fx-background-radius: 10; -fx-padding: 3 8; -fx-font-weight: bold; -fx-alignment: center;");
                            break;
                        case "teacher":
                            setStyle("-fx-background-color: #fef9e7; -fx-text-fill: #f39c12; -fx-background-radius: 10; -fx-padding: 3 8; -fx-font-weight: bold; -fx-alignment: center;");
                            break;
                        case "stuff":
                            setStyle("-fx-background-color: #f4ecf7; -fx-text-fill: #8e44ad; -fx-background-radius: 10; -fx-padding: 3 8; -fx-font-weight: bold; -fx-alignment: center;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });

        // Initialize Driver Table Columns
        driverNameTableCol.setCellValueFactory(new PropertyValueFactory<>("driverName"));
        driverPhoneCol.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));

        // Initialize Notification Table Columns
        notifMessageCol.setCellValueFactory(new PropertyValueFactory<>("message"));
        notifTypeCol.setCellValueFactory(new PropertyValueFactory<>("notificationType"));
        notifBusCol.setCellValueFactory(new PropertyValueFactory<>("busNumber"));
        notifDateCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        // Style notification type column
        notifTypeCol.setCellFactory(column -> new TableCell<Notification, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toUpperCase());
                    switch (item.toLowerCase()) {
                        case "cancelled":
                            setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 3 8; -fx-font-weight: bold;");
                            break;
                        case "delayed":
                            setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 3 8; -fx-font-weight: bold;");
                            break;
                        case "added":
                            setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 3 8; -fx-font-weight: bold;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });

        // Initialize Filters
        dayFilter.getItems().addAll("All", "Weekday", "Friday", "Saturday");
        dayFilter.getSelectionModel().select("All");

        tripFilter.getItems().addAll("All", "Student", "Teacher", "Stuff");
        tripFilter.getSelectionModel().select("All");

        // Load all data
        loadBuses();
        loadDrivers();
        loadNotifications();
        setupDriverSearchFilter();
    }

    // ==================== BUS MANAGEMENT METHODS ====================

    private void loadBuses() {
        busList.clear();
        String sql = "SELECT * FROM buses";
        String dayFilterValue = dayFilter.getSelectionModel().getSelectedItem();
        String tripFilterValue = tripFilter.getSelectionModel().getSelectedItem();
        String search = searchField.getText() == null ? "" : searchField.getText().trim();

        boolean whereAdded = false;
        if (dayFilterValue != null && !"All".equals(dayFilterValue)) {
            sql += " WHERE day_type=?";
            whereAdded = true;
        }
        if (tripFilterValue != null && !"All".equals(tripFilterValue)) {
            sql += whereAdded ? " AND" : " WHERE";
            sql += " trip_for=?";
            whereAdded = true;
        }
        if (!search.isEmpty()) {
            sql += whereAdded ? " AND" : " WHERE";
            sql += " (bus_number LIKE ? OR from_place LIKE ? OR to_place LIKE ? OR driver_name LIKE ?)";
        }
        sql += " ORDER BY departure_time";

        try (Connection conn = DBUtil.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int idx = 1;
            if (dayFilterValue != null && !"All".equals(dayFilterValue)) {
                ps.setString(idx++, dayFilterValue);
            }
            if (tripFilterValue != null && !"All".equals(tripFilterValue)) {
                ps.setString(idx++, tripFilterValue);
            }
            if (!search.isEmpty()) {
                String k = "%" + search + "%";
                ps.setString(idx++, k);
                ps.setString(idx++, k);
                ps.setString(idx++, k);
                ps.setString(idx++, k);
            }

            ResultSet rs = ps.executeQuery();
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

    @FXML
    private void handleRefresh() {
        loadBuses();
    }

    @FXML
    private void handleFilterChanged() {
        loadBuses();
    }

    @FXML
    private void handleSearch() {
        loadBuses();
    }

    @FXML
    private void handleAddBus() {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Add Bus");
        dialog.setHeaderText("Enter bus details");

        Label l1 = new Label("Bus No:");
        Label l2 = new Label("Time:");
        Label l3 = new Label("From:");
        Label l4 = new Label("To:");
        Label l5 = new Label("Day:");
        Label l6 = new Label("Trip For:");
        Label l7 = new Label("Driver Name:");

        TextField t1 = new TextField();
        t1.setPromptText("e.g., Bus 17");
        TextField t2 = new TextField();
        t2.setPromptText("e.g., 8:00 AM");
        TextField t3 = new TextField();
        t3.setPromptText("e.g., Campus");
        TextField t4 = new TextField();
        t4.setPromptText("e.g., BoroMath");

        ComboBox<String> c5 = new ComboBox<>();
        c5.getItems().addAll("Weekday", "Friday", "Saturday");
        c5.getSelectionModel().selectFirst();

        ComboBox<String> c6 = new ComboBox<>();
        c6.getItems().addAll("Student", "Teacher", "Stuff");
        c6.getSelectionModel().selectFirst();

        TextField t7 = new TextField();
        t7.setPromptText("Driver name");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.addRow(0, l1, t1);
        grid.addRow(1, l2, t2);
        grid.addRow(2, l3, t3);
        grid.addRow(3, l4, t4);
        grid.addRow(4, l5, c5);
        grid.addRow(5, l6, c6);
        grid.addRow(6, l7, t7);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                return new String[]{
                        t1.getText(), t2.getText(), t3.getText(), t4.getText(),
                        c5.getValue(), c6.getValue(), t7.getText()
                };
            }
            return null;
        });

        Optional<String[]> result = dialog.showAndWait();
        if (result.isPresent()) {
            String[] vals = result.get();
            try (Connection conn = DBUtil.connect()) {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO buses(bus_number,departure_time,from_place,to_place,day_type,trip_for,driver_name) VALUES (?,?,?,?,?,?,?)");
                for (int i = 0; i < 7; i++) ps.setString(i + 1, vals[i]);
                ps.executeUpdate();

                String message = "🚌 NEW BUS ADDED: Bus " + vals[0] + " at " + vals[1] + " from " + vals[3] + " to " + vals[4];
                DBUtil.addNotification(message, "added", vals[0]);

                handleRefresh();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Bus added! Notification sent to students.");
            } catch (SQLException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add bus: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleRemoveBus() {
        Bus selected = busTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a bus to remove");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete bus '" + selected.getBusNumber() + "'?\nThis will notify students about the cancellation.",
                ButtonType.OK, ButtonType.CANCEL);
        alert.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try (Connection conn = DBUtil.connect()) {
                    PreparedStatement ps = conn.prepareStatement("DELETE FROM buses WHERE id=?");
                    ps.setInt(1, selected.getId());
                    ps.executeUpdate();

                    String message = "❌ BUS CANCELLED: Bus " + selected.getBusNumber() +
                            " (" + selected.getDepartureTime() + " from " + selected.getFromPlace() +
                            " to " + selected.getToPlace() + ")";
                    DBUtil.addNotification(message, "cancelled", selected.getBusNumber());

                    handleRefresh();
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Bus removed! Cancellation notification sent to students.");
                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to remove bus: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleDelayBus() {
        Bus selected = busTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a bus to delay");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Delay Bus");
        dialog.setHeaderText("Delay Bus: " + selected.getBusNumber());
        dialog.setContentText("Enter delay information (e.g., 30 minutes late, reason for delay):");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String delayInfo = result.get();
            String message = "⏰ BUS DELAYED: Bus " + selected.getBusNumber() +
                    " (" + selected.getDepartureTime() + " from " + selected.getFromPlace() +
                    " to " + selected.getToPlace() + ") - " + delayInfo;
            DBUtil.addNotification(message, "delayed", selected.getBusNumber());

            showAlert(Alert.AlertType.INFORMATION, "Success", "Delay notification sent to students!");
            loadNotifications();
        }
    }

    // ==================== DRIVER MANAGEMENT METHODS ====================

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
            driverStatusLabel.setText("Total Drivers: " + driverList.size());
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load drivers: " + e.getMessage());
        }
    }

    private void setupDriverSearchFilter() {
        if (driverSearchField != null) {
            driverSearchField.textProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue == null || newValue.isEmpty()) {
                    loadDrivers();
                } else {
                    ObservableList<Driver> filteredList = FXCollections.observableArrayList();
                    try (Connection conn = DBUtil.connect();
                         PreparedStatement ps = conn.prepareStatement(
                                 "SELECT * FROM drivers WHERE driver_name LIKE ? OR phone_number LIKE ? ORDER BY driver_name")) {
                        String searchPattern = "%" + newValue + "%";
                        ps.setString(1, searchPattern);
                        ps.setString(2, searchPattern);
                        ResultSet rs = ps.executeQuery();
                        while (rs.next()) {
                            filteredList.add(new Driver(
                                    rs.getInt("id"),
                                    rs.getString("driver_name"),
                                    rs.getString("phone_number")
                            ));
                        }
                        driverTable.setItems(filteredList);
                        driverStatusLabel.setText("Found " + filteredList.size() + " drivers");
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            });
        }
    }

    @FXML
    private void handleAddDriver() {
        String name = driverNameField.getText().trim();
        String phone = phoneNumberField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {
            driverStatusLabel.setText("❌ Please enter both driver name and phone number");
            showAlert(Alert.AlertType.WARNING, "Incomplete Data", "Please enter both driver name and phone number");
            return;
        }

        if (!phone.matches("\\d{11,}")) {
            driverStatusLabel.setText("❌ Please enter a valid phone number (at least 11 digits)");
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
            driverStatusLabel.setText("✅ Driver '" + name + "' added successfully!");
            showAlert(Alert.AlertType.INFORMATION, "Success", "Driver '" + name + "' has been added.");
            loadDrivers();
        } catch (SQLException e) {
            driverStatusLabel.setText("❌ Error adding driver: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to add driver: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRemoveDriver() {
        Driver selected = driverTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            driverStatusLabel.setText("❌ Please select a driver to remove");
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
                        driverStatusLabel.setText("✅ Driver '" + selected.getDriverName() + "' removed successfully!");
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Driver '" + selected.getDriverName() + "' has been removed.");
                        loadDrivers();
                    }
                } catch (SQLException e) {
                    driverStatusLabel.setText("❌ Error removing driver: " + e.getMessage());
                    showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to remove driver: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }

    @FXML
    private void handleRefreshDrivers() {
        loadDrivers();
        if (driverSearchField != null) {
            driverSearchField.clear();
        }
        driverStatusLabel.setText("✅ Driver list refreshed!");
    }

    // ==================== NOTIFICATION MANAGEMENT METHODS ====================

    private void loadNotifications() {
        notificationList.clear();
        try (Connection conn = DBUtil.connect();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM notifications WHERE is_active = 1 ORDER BY created_at DESC");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                notificationList.add(new Notification(
                        rs.getInt("id"),
                        rs.getString("message"),
                        rs.getString("notification_type"),
                        rs.getString("bus_number"),
                        rs.getString("created_at"),
                        rs.getInt("is_active")
                ));
            }
            notificationTable.setItems(notificationList);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddNotification() {
        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Add Notification");
        dialog.setHeaderText("Create New Bus Notification");

        Label l1 = new Label("Notification Type:");
        Label l2 = new Label("Bus Number (optional):");
        Label l3 = new Label("Message:");

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("cancelled", "delayed", "added");
        typeBox.setValue("delayed");

        TextField busField = new TextField();
        busField.setPromptText("e.g., Bus 17 (leave empty if not bus-specific)");

        TextArea messageArea = new TextArea();
        messageArea.setPromptText("Enter notification message for students...");
        messageArea.setPrefRowCount(3);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.addRow(0, l1, typeBox);
        grid.addRow(1, l2, busField);
        grid.addRow(2, l3, messageArea);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(bt -> {
            if (bt == ButtonType.OK) {
                return new String[]{typeBox.getValue(), busField.getText(), messageArea.getText()};
            }
            return null;
        });

        Optional<String[]> result = dialog.showAndWait();
        if (result.isPresent()) {
            String[] vals = result.get();
            try (Connection conn = DBUtil.connect();
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO notifications (message, notification_type, bus_number, is_active) VALUES (?,?,?,1)")) {
                ps.setString(1, vals[2]);
                ps.setString(2, vals[0]);
                ps.setString(3, vals[1].isEmpty() ? null : vals[1]);
                ps.executeUpdate();
                loadNotifications();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Notification added successfully!");
            } catch (SQLException e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add notification: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleDeleteNotification() {
        Notification selected = notificationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a notification to delete");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete this notification?", ButtonType.OK, ButtonType.CANCEL);
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try (Connection conn = DBUtil.connect();
                     PreparedStatement ps = conn.prepareStatement("UPDATE notifications SET is_active = 0 WHERE id = ?")) {
                    ps.setInt(1, selected.getId());
                    ps.executeUpdate();
                    loadNotifications();
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Notification deleted successfully!");
                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete notification: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleRefreshNotifications() {
        loadNotifications();
    }

    // ==================== LOGOUT METHOD ====================

    @FXML
    private void handleLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to logout?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Logout");
        confirm.setHeaderText("Confirm Logout");

        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try {
                    Stage stage = (Stage) busTable.getScene().getWindow();
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login.fxml"));
                    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
                    Scene scene = new Scene(loader.load(), screenSize.getWidth(), screenSize.getHeight());

                    try {
                        java.net.URL cssUrl = getClass().getResource("/css/styles.css");
                        if (cssUrl != null) {
                            scene.getStylesheets().add(cssUrl.toExternalForm());
                        }
                    } catch (Exception e) {
                        System.out.println("Could not load CSS: " + e.getMessage());
                    }

                    stage.setScene(scene);
                    stage.setTitle("HSTU Dynamic Bus Schedule");
                    stage.setMaximized(true);
                } catch (Exception e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Logout Error", "Failed to logout: " + e.getMessage());
                }
            }
        });
    }

    // ==================== HELPER METHODS ====================

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}