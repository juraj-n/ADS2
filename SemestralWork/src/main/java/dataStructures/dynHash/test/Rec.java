package dataStructures.dynHash.test;

import dataStructures.dynHash.file.Record;

import java.io.*;
import java.util.BitSet;

public class Rec implements Record<Rec> {
    public static final int NAME_LENGTH = 20;
    public int id;
    public String name;

    public Rec(int id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public boolean isEqualTo(Rec other) {
        return this.id == other.id && this.name.equals(other.name);
    }
    @Override
    public int getSize() {
        return Integer.BYTES + NAME_LENGTH * Character.BYTES;
    }
    @Override
    public BitSet getHash() {
        return BitSet.valueOf(new long[] {this.id});
    }
    @Override
    public byte[] toBytes() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream outStream = new DataOutputStream(byteStream);

        try {
            outStream.writeInt(this.id);
            String padding = String.format("%-" + NAME_LENGTH + "s", this.name);
            outStream.writeChars(padding.substring(0, NAME_LENGTH));
        } catch (IOException ioex) {
            throw new IllegalStateException("Error creating byte array from Test Record. ", ioex);
        }

        return byteStream.toByteArray();
    }
    @Override
    public void fromBytes(byte[] bytes) {
        ByteArrayInputStream byteStream = new ByteArrayInputStream(bytes);
        DataInputStream inStream = new DataInputStream(byteStream);

        try {
            this.id = inStream.readInt();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < NAME_LENGTH; i++) {
                sb.append(inStream.readChar());
            }
            this.name = sb.toString().stripTrailing();
        } catch (IOException ioex) {
            throw new IllegalStateException("Error reading Test Record from bytes. ", ioex);
        }
    }
    @Override
    public Rec createClass() {
        return new Rec(-1, "");
    }
    @Override
    public void print() {
        System.out.println("ID: " + this.id + ", Name: " + this.name);
    }
}
