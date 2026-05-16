package com.sahaj.model;

import jakarta.persistence.*;

@Entity
@Table(name = "junction")
public class Junction {

    @Id
    @Column(name = "id", length = 3)
    private String id;

    @Column(name = "name", length = 100)
    private String name;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "zone_type", length = 30)
    private String zoneType;

    @Column(name = "neighbors", length = 50)
    private String neighbors;

    // NEW V2 FIELDS: Grid coordinates for vector math
    @Column(name = "grid_x")
    private Integer gridX;

    @Column(name = "grid_y")
    private Integer gridY;

    public Junction() {}

    public Junction(String id, String name, Double latitude, Double longitude,
                    String zoneType, String neighbors, Integer gridX, Integer gridY) {
        this.id = id;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
        this.zoneType = zoneType;
        this.neighbors = neighbors;
        this.gridX = gridX;
        this.gridY = gridY;
    }

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public String getZoneType() { return zoneType; }
    public void setZoneType(String zoneType) { this.zoneType = zoneType; }
    public String getNeighbors() { return neighbors; }
    public void setNeighbors(String neighbors) { this.neighbors = neighbors; }
    public Integer getGridX() { return gridX; }
    public void setGridX(Integer gridX) { this.gridX = gridX; }
    public Integer getGridY() { return gridY; }
    public void setGridY(Integer gridY) { this.gridY = gridY; }
}