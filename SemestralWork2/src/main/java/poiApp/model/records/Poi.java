package poiApp.model.records;

import dynamicHashFile.file.Record;
import poiApp.AppConstants;

import java.io.*;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.BitSet;
import java.util.Locale;

/**
 * Class represents an implementation of Record - POI; indexed by its unique ID in the Dynamic Hash File.
 *
 * @author Juraj Nižnanský
 * */
public class Poi implements Record<Poi> {
    private long id;
    private String name, desc;
    private double lat, lon;
    private LocalDateTime createdAt, updatedAt;

    public Poi() {
        this.id = -1;
        this.name = "";
        this.desc = "";
        this.lat = -500;
        this.lon = -500;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    public Poi(long id) {
        this.id = id;
    }

    @Override
    public boolean isEqualTo(Poi other) {
        return this.id == other.getId();
    }
    @Override
    public int getSize() {
        return Long.BYTES +                                     // ID
                Character.BYTES * AppConstants.NAME_LENGTH +    // Name
                Character.BYTES * AppConstants.DESC_LENGTH +    // Description
                Integer.BYTES +                                 // Latitude * 100_000
                Integer.BYTES +                                 // Longitude * 100_000
                Long.BYTES +                                    // Created At
                Long.BYTES;                                     // Updated At
    }
    @Override
    public BitSet getHash() { return BitSet.valueOf(new long[] {this.id}); }
    /**
     * Kód vytvorený pomocou AI, zdokumentované v kapitole 2.
     * */
    @Override
    public byte[] toBytes() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream outStream = new DataOutputStream(byteStream);

        try {
            // ID
            outStream.writeLong(this.id);
            // Name (10 characters)
            String namePadding = String.format("%-" + AppConstants.NAME_LENGTH + "s", this.name);
            outStream.writeChars(namePadding.substring(0, AppConstants.NAME_LENGTH));
            // Description (12 characters)
            String descPadding = String.format("%-" + AppConstants.DESC_LENGTH + "s", this.desc);
            outStream.writeChars(descPadding.substring(0, AppConstants.DESC_LENGTH));
            // Latitude * 100_000
            int latScaled = (int) Math.round(this.lat * 100_000);
            outStream.writeInt(latScaled);
            // Longitude * 100_000
            int lonScaled = (int) Math.round(this.lon * 100_000);
            outStream.writeInt(lonScaled);
            // Created At (as long)
            outStream.writeLong(this.createdAt.toEpochSecond(ZoneOffset.UTC));
            // Updated At (as long)
            outStream.writeLong(this.updatedAt.toEpochSecond(ZoneOffset.UTC));
        } catch (IOException ioex) {
            throw new IllegalStateException("Error creating byte array from POI. ", ioex);
        }

        return byteStream.toByteArray();
    }
    /**
     * Kód vytvorený pomocou AI, zdokumentované v kapitole 2.
     * */
    @Override
    public void fromBytes(byte[] bytes) {
        ByteArrayInputStream byteStream = new ByteArrayInputStream(bytes);
        DataInputStream inStream = new DataInputStream(byteStream);

        try {
            this.id = inStream.readLong();

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < AppConstants.NAME_LENGTH; i++) {
                sb.append(inStream.readChar());
            }
            this.name = sb.toString().stripTrailing();

            sb = new StringBuilder();
            for (int i = 0; i < AppConstants.DESC_LENGTH; i++) {
                sb.append(inStream.readChar());
            }
            this.desc = sb.toString().stripTrailing();

            this.lat = inStream.readInt() / 100_000.0;
            this.lon = inStream.readInt() / 100_000.0;

            this.createdAt = LocalDateTime.ofEpochSecond(inStream.readLong(), 0, ZoneOffset.UTC);
            this.updatedAt = LocalDateTime.ofEpochSecond(inStream.readLong(), 0, ZoneOffset.UTC);
        } catch (IOException ioex) {
            throw new IllegalStateException("Error reading POI from bytes. ", ioex);
        }
    }
    @Override
    public Poi createClass() { return new Poi(); }
    @Override
    public String toString() {
        return "ID: " + this.id
                + ", Name: " + this.name
                + ", Desc: " + this.desc
                + ", Lat: " + this.lat
                + ", Lon: " + this.lon
                + ", CreatedAt: " + this.createdAt
                + ", UpdatedAt: " + this.updatedAt;
    }
    public String toCsv() {
        return String.format(Locale.US, "%d;%s;%s;%.5f;%.5f;%s;%s%n",
                this.id, this.name, this.desc, this.lat, this.lon,
                this.createdAt, this.updatedAt);
    }


    public long getId() { return this.id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return this.name; }
    public void setName(String name) { this.name = name; }
    public String getDesc() { return this.desc; }
    public void setDesc(String desc) { this.desc = desc; }
    public double getLatitude() { return this.lat; }
    public void setLatitude(double lat) { this.lat = lat; }
    public double getLongitude() { return this.lon; }
    public void setLongitude(double lon) { this.lon = lon; }
    public LocalDateTime getCreatedAt() { return this.createdAt; }
    public void setCreatedAt(LocalDateTime dateTime) { this.createdAt = dateTime; }
    public LocalDateTime getUpdatedAt() { return this.updatedAt; }
    public void setUpdatedAt(LocalDateTime dateTime) { this.updatedAt = dateTime; }
}
