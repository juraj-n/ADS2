package dynamicHashFile.indexTrie;

import dynamicHashFile.file.Record;
import dynamicHashFile.indexTrie.IndexNode;

/**
 * Class represents internal branching node in the binary index trie, holding references to the left and right child nodes.
 *
 * @param <T> the type of records indexed by the trie
 * @author Juraj Nižnanský
 * */
public class InternalNode<T extends Record<T>> extends IndexNode<T> {
    private IndexNode<T> _leftSon;
    private IndexNode<T> _rightSon;

    public IndexNode<T> getLeftSon() { return this._leftSon; }
    public void setLeftSon(IndexNode<T> son) { this._leftSon = son; }
    public IndexNode<T> getRightSon() { return this._rightSon; }
    public void setRightSon(IndexNode<T> son) { this._rightSon = son; }
}
