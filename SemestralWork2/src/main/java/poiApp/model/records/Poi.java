package poiApp.model.records;

import dynamicHashFile.file.Record;

import java.time.LocalDateTime;
import java.util.BitSet;

public class Poi implements Record<Poi> {
    private String id;
    private String name, description, address;
    private double latitude, longitude;
    private LocalDateTime createdAt, updatedAt;

    @Override
    public boolean isEqualTo(Poi other) {
        return false;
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
    public Poi createClass() {
        return null;
    }

    @Override
    public void print() {

    }
}
