package model;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class Driver {
    private final SimpleIntegerProperty id;
    private final SimpleStringProperty driverName;
    private final SimpleStringProperty phoneNumber;

    public Driver(int id, String driverName, String phoneNumber) {
        this.id = new SimpleIntegerProperty(id);
        this.driverName = new SimpleStringProperty(driverName);
        this.phoneNumber = new SimpleStringProperty(phoneNumber);
    }

    public int getId() { return id.get(); }
    public String getDriverName() { return driverName.get(); }
    public String getPhoneNumber() { return phoneNumber.get(); }
}