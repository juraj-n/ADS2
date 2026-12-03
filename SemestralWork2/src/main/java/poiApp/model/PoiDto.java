package poiApp.model;

import java.time.LocalDateTime;

/**
 * Class represents a DTO that is shown in the Main View.
 *
 * @author Juraj Nižnanský
 * */
public class PoiDto {
    private long id;
    private String name, desc;
    private double lat, lon;
    private LocalDateTime createdAt, updatedAt;

    public PoiDto(long id, String name, String desc, double lat, double lon, LocalDateTime crAt, LocalDateTime upAt) {
        this.id = id;
        this.name = name;
        this.desc = desc;
        this.lat = lat;
        this.lon = lon;
        this.createdAt = crAt;
        this.updatedAt = upAt;
    }

    public long getId() { return this.id; }
    public String getName() { return this.name; }
    public String getDescription() { return this.desc; }
    public double getLatitude() { return this.lat; }
    public double getLongitude() { return this.lon; }
    public LocalDateTime getCreatedAt() { return this.createdAt; }
    public LocalDateTime getUpdatedAt() { return this.updatedAt; }
}
