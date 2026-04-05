package application;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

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
                    Scene scene = new Scene(loader.load(), 1200, 700);
                    stage.setScene(scene);
                } else if ("driver".equalsIgnoreCase(role)) {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/driver.fxml"));
                    Scene scene = new Scene(loader.load(), 1000, 600);
                    stage.setScene(scene);
                } else {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/student.fxml"));
                    Scene scene = new Scene(loader.load(), 1200, 700);
                    stage.setScene(scene);
                }
            } else {
                statusLabel.setText("Invalid username or password");
            }
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDriverLogin() {
        // Auto-fill driver credentials for quick access
        usernameField.setText("driver");
        passwordField.setText("driver123");
        handleLogin();
    }
}