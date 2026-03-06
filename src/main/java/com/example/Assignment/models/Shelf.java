package com.example.Assignment.models;

public class Shelf {

    private String id;
    private String shelfName;
    private String partNumber;

    public Shelf() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getShelfName() { return shelfName; }
    public void setShelfName(String shelfName) { this.shelfName = shelfName; }

    public String getPartNumber() { return partNumber; }
    public void setPartNumber(String partNumber) { this.partNumber = partNumber; }
}