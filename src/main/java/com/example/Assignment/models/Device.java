package com.example.Assignment.models;

public class Device {

    private String id;
    private String deviceName;
    private String partNumber;
    private String buildingName;
    private String deviceType;
    private int numberOfShelfPositions;

    public Device() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }

    public String getPartNumber() { return partNumber; }
    public void setPartNumber(String partNumber) { this.partNumber = partNumber; }

    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }

    public String getDeviceType() { return deviceType; }
    public void setDeviceType(String deviceType) { this.deviceType = deviceType; }

    public int getNumberOfShelfPositions() { return numberOfShelfPositions; }
    public void setNumberOfShelfPositions(int numberOfShelfPositions) {
        this.numberOfShelfPositions = numberOfShelfPositions;
    }
}