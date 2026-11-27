package poiApp.model;

import java.time.LocalDateTime;

public class PoiDto {
    private String id;
    private String name, description, address;
    private double latitude, longitude;
    private LocalDateTime createdAt, updatedAt;
}
