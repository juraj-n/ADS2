package poiApp.model;

import java.time.LocalDateTime;

public class PoiDto {
    private long id;
    private String name, desc;
    private double lat, lon;
    private LocalDateTime createdAt, updatedAt;

    public long getId() { return this.id; }
    public String getName() { return this.name; }
    public String getDescription() { return this.desc; }
    public double getLatitude() { return this.lat; }
    public double getLongitude() { return this.lon; }
    public LocalDateTime getCreatedAt() { return this.createdAt; }
    public LocalDateTime getUpdatedAt() { return this.updatedAt; }
}
