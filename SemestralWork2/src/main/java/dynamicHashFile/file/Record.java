package dynamicHashFile.file;

import java.util.BitSet;

/**
 * Interface represents a serializable and hashable data record stored inside Dynamic Hash File.
 *
 * @param <T> the type of the record
 * @author Juraj Nižnanský
 * */
public interface Record<T> {
    /**
     * @param other the record to compare with
     * @return TRUE if the records are equal, FALSE otherwise
     * */
    boolean isEqualTo(T other);
    /**
     * @return INT size of the record in bytes
     * */
    int getSize();
    /**
     * @return BitSet that represents the hash of the record as a bit sequence.
     * */
    BitSet getHash();
    /**
     * Serializes the record to bytes.
     *
     * @return BYTE ARRAY containing serialized record data
     * */
    byte[] toBytes();
    /**
     * Deserializes data from byte array to the record.
     *
     * @param bytes the byte array containg serialized data
     * */
    void fromBytes(byte[] bytes);
    /**
     * Creates a new empty instance of the type T.
     *
     * @return T as a new instance
     * */
    T createClass();
}
