package application;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private javafx.scene.control.Label statusLabel;
    @FXML private javafx.scene.layout.VBox loginPanel;
    @FXML private javafx.scene.layout.VBox mainButtonsPanel;

    @FXML
    public void initialize() {
        // Initially show main buttons, hide login panel
        if (mainButtonsPanel != null) {
            mainButtonsPanel.setVisible(true);
        }
        if (loginPanel != null) {
            loginPanel.setVisible(false);
        }
    }

    @FXML
    private void handleAdminLogin() {
        // Show login panel for admin
        if (mainButtonsPanel != null) {
            mainButtonsPanel.setVisible(false);
        }
        if (loginPanel != null) {
            loginPanel.setVisible(true);
        }
        statusLabel.setText("Enter Admin Credentials");
    }

    @FXML
    private void handleBusSchedule() {
        // Open student view (bus schedule)
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/student.fxml"));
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

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("HSTU Bus Schedule - Student View");
            stage.setMaximized(true);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not open bus schedule: " + e.getMessage());
        }
    }

    @FXML
    private void handleDriverInformation() {
        // Open driver information view (read-only for public)
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/driver_info.fxml"));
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

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("HSTU Bus Schedule - Driver Information");
            stage.setMaximized(true);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not open driver information: " + e.getMessage());
        }
    }

    @FXML
    private void handleBackToMain() {
        // Go back to main menu
        if (mainButtonsPanel != null) {
            mainButtonsPanel.setVisible(true);
        }
        if (loginPanel != null) {
            loginPanel.setVisible(false);
        }
        usernameField.clear();
        passwordField.clear();
        statusLabel.setText("");
    }

    @FXML
    private void handleLogin() {
        String u = usernameField.getText();
        String p = passwordField.getText();

        try (Connection conn = DBUtil.connect()) {
            PreparedStatement ps = conn.prepareStatement("SELECT role FROM users WHERE username=? AND password=?");
            ps.setString(1, u);
            ps.setString(2, p);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String role = rs.getString("role");
                Stage stage = (Stage) usernameField.getScene().getWindow();
                if ("admin".equalsIgnoreCase(role)) {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/admin.fxml"));
                    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
                    Scene scene = new Scene(loader.load(), screenSize.getWidth(), screenSize.getHeight());
                    stage.setScene(scene);
                    stage.setTitle("HSTU Bus Schedule - Admin Panel");
                    stage.setMaximized(true);
                } else {
                    showAlert(Alert.AlertType.ERROR, "Access Denied", "Only admin can login here. Use Bus Schedule button for viewing schedule.");
                    handleBackToMain();
                }
            } else {
                statusLabel.setText("Invalid username or password");
            }
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
            e.printStackTrace();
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