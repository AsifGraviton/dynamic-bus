package application;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import model.Notification;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class NotificationController {

    @FXML private TableView<Notification> notificationTable;
    @FXML private TableColumn<Notification, String> messageCol;
    @FXML private TableColumn<Notification, String> notificationTypeCol;
    @FXML private TableColumn<Notification, String> busNumberCol;
    @FXML private TableColumn<Notification, String> createdAtCol;
    @FXML private Label statusLabel;

    private final ObservableList<Notification> notificationList = FXCollections.observableArrayList();
    private javafx.animation.Timeline autoRefreshTimeline;

    @FXML
    public void initialize() {
        // Initialize table columns
        messageCol.setCellValueFactory(new PropertyValueFactory<>("message"));
        notificationTypeCol.setCellValueFactory(new PropertyValueFactory<>("notificationType"));
        busNumberCol.setCellValueFactory(new PropertyValueFactory<>("busNumber"));
        createdAtCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        // Style notification type column with colored badges
        notificationTypeCol.setCellFactory(column -> new TableCell<Notification, String>() {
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
                            setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 3 8; -fx-font-weight: bold; -fx-alignment: center;");
                            break;
                        case "delayed":
                            setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 3 8; -fx-font-weight: bold; -fx-alignment: center;");
                            break;
                        case "added":
                            setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 3 8; -fx-font-weight: bold; -fx-alignment: center;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });

        // Format date column for better display
        createdAtCol.setCellFactory(column -> new TableCell<Notification, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    try {
                        // Format the date for better readability
                        if (item.contains(".")) {
                            item = item.substring(0, item.indexOf("."));
                        }
                        setText(item);
                    } catch (Exception e) {
                        setText(item);
                    }
                }
            }
        });

        loadNotifications();
        startAutoRefresh();
    }

    private void loadNotifications() {
        notificationList.clear();
        String sql = "SELECT * FROM notifications WHERE is_active = 1 ORDER BY created_at DESC";

        try (Connection conn = DBUtil.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Notification notification = new Notification(
                        rs.getInt("id"),
                        rs.getString("message"),
                        rs.getString("notification_type"),
                        rs.getString("bus_number"),
                        rs.getString("created_at"),
                        rs.getInt("is_active")
                );
                notificationList.add(notification);
            }
            notificationTable.setItems(notificationList);

            // Update status label
            if (notificationList.isEmpty()) {
                statusLabel.setText("📭 No active notifications at this time");
                statusLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-weight: normal;");
            } else {
                statusLabel.setText("📢 " + notificationList.size() + " active notification(s)");
                statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            }

        } catch (SQLException e) {
            statusLabel.setText("❌ Error loading notifications: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load notifications: " + e.getMessage());
        }
    }

    private void startAutoRefresh() {
        // Auto-refresh every 30 seconds
        autoRefreshTimeline = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(javafx.util.Duration.seconds(30), e -> {
                    loadNotifications();
                    // Flash status label to indicate refresh
                    statusLabel.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
                    statusLabel.setText("🔄 Refreshing notifications...");
                    javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1));
                    pause.setOnFinished(event -> {
                        if (notificationList.isEmpty()) {
                            statusLabel.setText("📭 No active notifications at this time");
                            statusLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-weight: normal;");
                        } else {
                            statusLabel.setText("📢 " + notificationList.size() + " active notification(s)");
                            statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                        }
                    });
                    pause.play();
                })
        );
        autoRefreshTimeline.setCycleCount(javafx.animation.Timeline.INDEFINITE);
        autoRefreshTimeline.play();
    }

    @FXML
    private void handleRefresh() {
        loadNotifications();
        // Show temporary success message
        String originalText = statusLabel.getText();
        statusLabel.setText("✅ Notifications refreshed!");
        statusLabel.setStyle("-fx-text-fill: #2ecc71; -fx-font-weight: bold;");

        // Revert after 2 seconds
        javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(2));
        pause.setOnFinished(event -> {
            if (notificationList.isEmpty()) {
                statusLabel.setText("📭 No active notifications at this time");
                statusLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-weight: normal;");
            } else {
                statusLabel.setText("📢 " + notificationList.size() + " active notification(s)");
                statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            }
        });
        pause.play();
    }

    @FXML
    private void handleBackToSchedule() {
        // Stop auto-refresh when leaving
        if (autoRefreshTimeline != null) {
            autoRefreshTimeline.stop();
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/student.fxml"));
            Scene scene = new Scene(loader.load(), 1200, 700);

            // Try to load CSS
            try {
                java.net.URL cssUrl = getClass().getResource("/css/styles.css");
                if (cssUrl != null) {
                    scene.getStylesheets().add(cssUrl.toExternalForm());
                } else {
                    System.out.println("CSS file not found, running without styles");
                }
            } catch (Exception e) {
                System.out.println("Could not load CSS: " + e.getMessage());
            }

            Stage stage = (Stage) notificationTable.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("HSTU Dynamic Bus Schedule - Student View");
            stage.setMinWidth(800);
            stage.setMinHeight(600);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Could not return to schedule: " + e.getMessage());
        }
    }

    @FXML
    private void handleMarkAsRead() {
        Notification selected = notificationTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a notification to mark as read");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Mark this notification as read?\n\nMessage: " + selected.getMessage(),
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Mark as Read");
        confirm.setHeaderText("Confirm");

        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try (Connection conn = DBUtil.connect();
                     PreparedStatement ps = conn.prepareStatement("UPDATE notifications SET is_active = 0 WHERE id = ?")) {
                    ps.setInt(1, selected.getId());
                    int rowsAffected = ps.executeUpdate();

                    if (rowsAffected > 0) {
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Notification marked as read!");
                        loadNotifications(); // Refresh the list
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update notification: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleMarkAllAsRead() {
        if (notificationList.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "No Notifications", "There are no notifications to mark as read");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Mark all " + notificationList.size() + " notifications as read?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Mark All as Read");
        confirm.setHeaderText("Confirm");

        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                try (Connection conn = DBUtil.connect();
                     PreparedStatement ps = conn.prepareStatement("UPDATE notifications SET is_active = 0 WHERE is_active = 1")) {
                    int rowsAffected = ps.executeUpdate();

                    if (rowsAffected > 0) {
                        showAlert(Alert.AlertType.INFORMATION, "Success", rowsAffected + " notification(s) marked as read!");
                        loadNotifications(); // Refresh the list
                    }
                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update notifications: " + e.getMessage());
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

    // Clean up method to stop auto-refresh when controller is destroyed
    public void cleanup() {
        if (autoRefreshTimeline != null) {
            autoRefreshTimeline.stop();
        }
    }
}