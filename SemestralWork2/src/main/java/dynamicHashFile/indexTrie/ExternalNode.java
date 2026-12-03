package dynamicHashFile.indexTrie;

import dynamicHashFile.file.Record;

/**
 * Class represents an external (leaf) node in the binary index trie that references a data block.
 *
 * @param <T> the type of records indexed by the trie
 * @author Juraj Nižnanský
 * */
public class ExternalNode<T extends Record<T>> extends IndexNode<T> {
    private int _count = 0;
    private int _index = -1; // -1 - no block allocated yet

    public void addCount() { this._count++; }
    public int getCount() { return this._count; }
    public void setCount(int count) { this._count = count; }

    public int getBlockIndex() { return this._index; }
    public void setBlockIndex(int index) { this._index = index; }
}
