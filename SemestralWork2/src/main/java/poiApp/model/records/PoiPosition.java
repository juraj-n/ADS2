package poiApp.model.records;

import dynamicHashFile.file.Record;
import poiApp.AppConstants;

import java.io.*;
import java.nio.ByteBuffer;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;

/**
 * Class represents an implementation of Record - grouping the POIs that share the same coordinates.
 *
 * @author Juraj Nižnanský
 * */
public class PoiPosition implements Record<PoiPosition> {
    private int poiCount = 0;
    private double lat, lon;
    private long[] id;
    private String[] name, desc;
    private LocalDateTime[] createdAt, updatedAt;

    public PoiPosition() {
        this.id = new long[AppConstants.EQUAL_POS_COUNT];
        this.name = new String[AppConstants.EQUAL_POS_COUNT];
        Arrays.fill(this.name, "");
        this.desc = new String[AppConstants.EQUAL_POS_COUNT];
        Arrays.fill(this.desc, "");
        this.createdAt = new LocalDateTime[AppConstants.EQUAL_POS_COUNT];
        Arrays.fill(this.createdAt, LocalDateTime.now());
        this.updatedAt = new LocalDateTime[AppConstants.EQUAL_POS_COUNT];
        Arrays.fill(this.updatedAt, LocalDateTime.now());
    }
    public PoiPosition(double lat, double lon) {
        this();
        this.lat = lat;
        this.lon = lon;
    }
    public PoiPosition(double lat, double lon, long id, String name, String desc, LocalDateTime crAt, LocalDateTime upAt) {
        this();
        this.lat = lat;
        this.lon = lon;
        this.insert(id, name, desc, crAt, upAt);

    }

    public boolean isFull() { return this.poiCount >= AppConstants.EQUAL_POS_COUNT; }
    /**
     * Appends a new POI to this geographic position.
     * */
    public void insert(long id, String name, String desc, LocalDateTime crAt, LocalDateTime upAt) {
        this.id[this.poiCount] = id;
        this.name[this.poiCount] = name;
        this.desc[this.poiCount] = desc;
        this.createdAt[this.poiCount] = crAt;
        this.updatedAt[this.poiCount] = upAt;

        this.poiCount++;
    }
    /**
     * Removes the POI based on its ID and shifts remaining entries.
     * */
    public void remove(long id) {
        int index = -1;
        for (int i = 0; i < this.poiCount; i++) {
            if (this.id[i] == id) {
                index = i;
                break;
            }
        }
        if (index == -1)
            return;

        for (int i = index; i < this.poiCount - 1; i++) {
            this.id[i] = this.id[i + 1];
            this.name[i] = this.name[i + 1];
            this.desc[i] = this.desc[i + 1];
            this.createdAt[i] = this.createdAt[i + 1];
            this.updatedAt[i] = this.updatedAt[i + 1];
        }

        this.id[this.poiCount - 1] = 0;
        this.name[this.poiCount - 1] = "";
        this.desc[this.poiCount - 1] = "";
        this.createdAt[this.poiCount - 1] = LocalDateTime.now();
        this.updatedAt[this.poiCount - 1] = LocalDateTime.now();

        this.poiCount--;
    }

    @Override
    public boolean isEqualTo(PoiPosition other) {
        return this.lat == other.getLatitude() && this.lon == other.getLongitude();
    }
    @Override
    public int getSize() {
        return Integer.BYTES +                                                              // Poi Count
                AppConstants.EQUAL_POS_COUNT * Long.BYTES +                                 // IDs
                AppConstants.EQUAL_POS_COUNT * Character.BYTES * AppConstants.NAME_LENGTH + // Names
                AppConstants.EQUAL_POS_COUNT * Character.BYTES * AppConstants.DESC_LENGTH + // Descriptions
                Integer.BYTES +                                                             // Latitude * 100_000
                Integer.BYTES +                                                             // Longitude + 100_000
                AppConstants.EQUAL_POS_COUNT * Long.BYTES +                                 // Created Ats
                AppConstants.EQUAL_POS_COUNT * Long.BYTES;                                  // Updated Ats
    }
    /**
     * Kód vytvorený pomocou AI, zdokumentované v kapitole 3.
     * */
    @Override
    public BitSet getHash() {
        int latScaled = (int) Math.round(this.lat * 100_000);
        int lonScaled = (int) Math.round(this.lon * 100_000);
        return BitSet.valueOf(
                ByteBuffer.allocate(Integer.BYTES * 2)
                        .putInt(latScaled)
                        .putInt(lonScaled)
                        .array()
        );
    }
    @Override
    public byte[] toBytes() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream outStream = new DataOutputStream(byteStream);

        try {
            // Poi Count
            outStream.writeInt(this.poiCount);
            // Latitude * 100_000
            int latScaled = (int) Math.round(this.lat * 100_000);
            outStream.writeInt(latScaled);
            // Latitude * 100_000
            int lonScaled = (int) Math.round(this.lon * 100_000);
            outStream.writeInt(lonScaled);

            for (int i = 0; i < AppConstants.EQUAL_POS_COUNT; i++) {
                // ID
                outStream.writeLong(this.id[i]);
                // Name (10 characters)
                String namePadding = String.format("%-" + AppConstants.NAME_LENGTH + "s", this.name[i]);
                outStream.writeChars(namePadding.substring(0, AppConstants.NAME_LENGTH));
                // Description (12 characters)
                String descPadding = String.format("%-" + AppConstants.DESC_LENGTH + "s", this.desc[i]);
                outStream.writeChars(descPadding.substring(0, AppConstants.DESC_LENGTH));
                // Created At (as long)
                outStream.writeLong(this.createdAt[i].toEpochSecond(ZoneOffset.UTC));
                // Updated At (as long)
                outStream.writeLong(this.updatedAt[i].toEpochSecond(ZoneOffset.UTC));
            }
        } catch (IOException ioex) {
            throw new IllegalStateException("Error creating byte array from PoiPosition. ", ioex);
        }

        return byteStream.toByteArray();
    }
    @Override
    public void fromBytes(byte[] bytes) {
        ByteArrayInputStream byteStream = new ByteArrayInputStream(bytes);
        DataInputStream inStream = new DataInputStream(byteStream);

        try {
            this.poiCount = inStream.readInt();

            this.lat = inStream.readInt() / 100_000.0;
            this.lon = inStream.readInt() / 100_000.0;

            for (int i = 0; i < AppConstants.EQUAL_POS_COUNT; i++) {
                this.id[i] = inStream.readLong();

                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < AppConstants.NAME_LENGTH; j++) {
                    sb.append(inStream.readChar());
                }
                this.name[i] = sb.toString().stripTrailing();

                sb = new StringBuilder();
                for (int j = 0; j < AppConstants.DESC_LENGTH; j++) {
                    sb.append(inStream.readChar());
                }
                this.desc[i] = sb.toString().stripTrailing();

                this.createdAt[i] = LocalDateTime.ofEpochSecond(inStream.readLong(), 0, ZoneOffset.UTC);
                this.updatedAt[i] = LocalDateTime.ofEpochSecond(inStream.readLong(), 0, ZoneOffset.UTC);
            }
        } catch (IOException ioex) {
            throw new IllegalStateException("Error reading PoiPosition from bytes. ", ioex);
        }
    }
    @Override
    public PoiPosition createClass() { return new PoiPosition(); }
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Poi Count: ").append(this.poiCount)
                .append(", Lat: ").append(this.lat)
                .append(", Lon: ").append(this.lon)
                .append(System.lineSeparator());

        for (int i = 0; i < this.poiCount; i++) {
            sb.append("    [").append(i).append("] ID: ").append(this.id[i])
                    .append(", Name: ").append(this.name[i])
                    .append(", Desc: ").append(this.desc[i])
                    .append(", CreatedAt: ").append(this.createdAt[i])
                    .append(", UpdatedAt: ").append(this.updatedAt[i]);
            if (i < this.poiCount - 1)
                sb.append(System.lineSeparator());
        }
        return sb.toString();
    }

    public int getPoiCount() { return this.poiCount; }
    public double getLatitude() { return this.lat; }
    public double getLongitude() { return this.lon; }
    public long getId(int index) { return this.id[index]; }
    public String getName(int index) { return this.name[index]; }
    public String getDesc(int index) { return this.desc[index]; }
    public LocalDateTime getCreatedAt(int index) { return this.createdAt[index]; }
    public LocalDateTime getUpdatedAt(int index) {return this.updatedAt[index]; }
}
