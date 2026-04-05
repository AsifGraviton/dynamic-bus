package model;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class Notification {
    private final SimpleIntegerProperty id;
    private final SimpleStringProperty message;
    private final SimpleStringProperty notificationType;
    private final SimpleStringProperty busNumber;
    private final SimpleStringProperty createdAt;
    private final SimpleIntegerProperty isActive;

    public Notification(int id, String message, String notificationType, String busNumber, String createdAt, int isActive) {
        this.id = new SimpleIntegerProperty(id);
        this.message = new SimpleStringProperty(message);
        this.notificationType = new SimpleStringProperty(notificationType);
        this.busNumber = new SimpleStringProperty(busNumber != null ? busNumber : "");
        this.createdAt = new SimpleStringProperty(createdAt);
        this.isActive = new SimpleIntegerProperty(isActive);
    }

    public int getId() { return id.get(); }
    public String getMessage() { return message.get(); }
    public String getNotificationType() { return notificationType.get(); }
    public String getBusNumber() { return busNumber.get(); }
    public String getCreatedAt() { return createdAt.get(); }
    public int getIsActive() { return isActive.get(); }
}