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
import model.Driver;

import java.sql.*;

public class DriverInfoController {

    @FXML private TableView<Driver> driverTable;
    @FXML private TableColumn<Driver, String> driverNameCol;
    @FXML private TableColumn<Driver, String> phoneNumberCol;
    @FXML private TextField searchField;
    @FXML private Label statusLabel;

    private final ObservableList<Driver> driverList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        driverNameCol.setCellValueFactory(new PropertyValueFactory<>("driverName"));
        phoneNumberCol.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));

        loadDrivers();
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
            statusLabel.setText("Total Drivers: " + driverList.size());
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load drivers: " + e.getMessage());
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
                    statusLabel.setText("Found " + driverList.size() + " drivers");
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    @FXML
    private void handleRefresh() {
        loadDrivers();
        searchField.clear();
        statusLabel.setText("Refreshed!");
    }

    @FXML
    private void handleBackToMain() {
        try {
            Stage stage = (Stage) driverTable.getScene().getWindow();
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
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Failed to return to main menu: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}