package poiApp.model.records;

import dynamicHashFile.file.Record;
import poiApp.AppConstants;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

public class PoiPosition implements Record<PoiPosition> {
    private int poiCount;
    private double lat, lon;
    private final ArrayList<Poi> pois = new ArrayList<>(AppConstants.EQUAL_POS_COUNT);

    // TODO: change array list to multiple arrays of values (e.g. name, desc)

    public PoiPosition() {}
    public PoiPosition(double lat, double lon) {
        this.lat = lat;
        this.lon = lon;
    }
    public boolean isFull() { return this.poiCount >= AppConstants.EQUAL_POS_COUNT; }
    public boolean insertPoi(Poi poi) {
        if (this.pois.size() < AppConstants.EQUAL_POS_COUNT) {
            this.pois.add(poi);
            return true;
        }
        return false;
    }
    public double getLatitude() { return this.lat; }
    public double getLongitude() { return this.lon; }
    public List<Poi> getPois() { return this.pois; }

    @Override
    public boolean isEqualTo(PoiPosition other) {
        return this.lat == other.getLatitude() && this.lat == other.getLongitude();
    }
    @Override
    public int getSize() {
        return 0;
    }
    @Override
    public BitSet getHash() {
        return null;
    }

    @Override
    public byte[] toBytes() {
        return new byte[0];
    }

    @Override
    public void fromBytes(byte[] bytes) {

    }

    @Override
    public PoiPosition createClass() {
        return null;
    }

    @Override
    public String toString() {
        return "";
    }
}
