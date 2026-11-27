package poiApp.model;

import poiApp.AppConstants;

public class PoiPosition {
    private double lat, lon;
    private Poi[] pois;

    public PoiPosition() {
        this.pois = new Poi[AppConstants.EQUAL_POS_COUNT];
    }
}
