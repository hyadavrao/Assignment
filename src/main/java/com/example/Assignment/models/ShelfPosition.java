package com.example.Assignment.models;

public class ShelfPosition {

    private String id;
    private String deviceId;
    private int positionNumber;

    public ShelfPosition() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }

    public int getPositionNumber() { return positionNumber; }
    public void setPositionNumber(int positionNumber) { this.positionNumber = positionNumber; }
}