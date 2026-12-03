package dynamicHashFile.indexTrie;

import dynamicHashFile.file.Record;

/**
 * Class represents a base node in binary index trie.
 *
 * @param <T> the types of records indexed by the trie
 * @author Juraj Nižnanský
 * */
public class IndexNode<T extends Record<T>> {
    private InternalNode<T> _parent;

    public InternalNode<T> getParent() { return this._parent; }
    public void setParent(InternalNode<T> parent) { this._parent = parent; }
}
