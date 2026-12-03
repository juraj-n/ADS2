package dynamicHashFile.file;

import dynamicHashFile.indexTrie.ExternalNode;
import dynamicHashFile.indexTrie.IndexNode;
import dynamicHashFile.indexTrie.InternalNode;

import java.io.*;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.LinkedList;
import java.util.List;

/**
 * Class represent Dynamic Hash File data structure backed by a binary trie index.
 *
 * @param <T> the type of record stored in the file.
 * @author Juraj Nižnanský
 * */
public class DynHashFile<T extends Record<T>> {
    private IndexNode<T> _root;
    private RandomAccessFile _file;
    private final String _fileName;
    private final T _prototype;
    private int _blockFactor;
    private int _blockCount = 0;
    private LinkedList<Integer> _freeBlocks = new LinkedList<>();

    public DynHashFile(int blockFactor, String fileName, T prototype) {
        this._fileName = fileName;
        this._blockFactor = blockFactor;
        this._prototype = prototype;

        this._root = new ExternalNode<>();
    }

    /**
     * Opens the file and loads the existing metadata if possible or initializes an empty structure.
     *
     * @throws IllegalStateException if an error occurs during opening the file
     * */
    public void open() {
        File meta = new File(this._fileName + ".meta");
        File data = new File(this._fileName + ".data");
        boolean filesExist = meta.exists() && data.exists();

        try {
            this._file = new RandomAccessFile(data, "rw");

            if (filesExist) {
                this.loadFromMetadata(meta);
            } else {
                this._file.setLength(0);
                meta.delete();
                this._root = new ExternalNode<>();
                this._blockCount = 0;
                this._freeBlocks = new LinkedList<>();
            }
        } catch (IOException ioex) {
            throw new IllegalStateException("Error opening file! ", ioex);
        }
    }
    /**
     * Kód vytvorený pomocou AI, zdokumentované v kapitole 1.
     * */
    private void loadFromMetadata(File metadata) {
        try (BufferedReader br = new BufferedReader(new FileReader(metadata))) {
            int blockFactor = Integer.parseInt(br.readLine());
            int blockCount = Integer.parseInt(br.readLine());

            int freeCount = Integer.parseInt(br.readLine());
            LinkedList<Integer> freeBlocks = new LinkedList<>();
            for (int i = 0; i < freeCount; i++)
                freeBlocks.add(Integer.parseInt(br.readLine()));

            IndexNode<T> root = null;
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(" ");
                String path = parts[0];

                ExternalNode<T> external = new ExternalNode<>();
                external.setBlockIndex(Integer.parseInt(parts[1]));
                external.setCount(Integer.parseInt(parts[2]));

                if (path.equals("-")) {
                    root = external;
                    break;
                }
                if (root == null)
                    root = new InternalNode<>();

                InternalNode<T> current = (InternalNode<T>) root;
                for (int i = 0; i < path.length(); i++) {
                    boolean goRight = path.charAt(i) == '1';
                    boolean lastBit = i == path.length() - 1;

                    IndexNode<T> next;
                    if (lastBit) {
                        next = external;
                    } else {
                        next = goRight ? current.getRightSon() : current.getLeftSon();
                        if (next == null)
                            next = new InternalNode<>();
                    }

                    next.setParent(current);
                    if (goRight)
                        current.setRightSon(next);
                    else
                        current.setLeftSon(next);

                    if (!lastBit)
                        current = (InternalNode<T>) next;
                }
            }

            this._blockFactor = blockFactor;
            this._blockCount = blockCount;
            this._freeBlocks = freeBlocks;
            this._root = root;
        } catch (IOException ioex) {
            throw new IllegalStateException("Error reading metadata! ", ioex);
        }
    }

    /**
     * Closes the file and saves the index trie and other metadata into separate file.
     *
     * @throws IllegalStateException if an error occurs during writing the metadata file
     * */
    public void close() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(this._fileName + ".meta"))) {
            bw.write(this._blockFactor + "\n");
            bw.write(this._blockCount + "\n");

            bw.write(this._freeBlocks.size() + "\n");
            for (int index : this._freeBlocks) {
                bw.write(index + "\n");
            }

            this.writeIndexTrie(bw);
        } catch (IOException ioex) {
            throw new IllegalStateException("Error writing metadata file! ", ioex);
        }

        try {
            this._file.close();
            this._file = null;
        } catch (IOException ioex) {
            System.out.println(ioex.getMessage());
        }
    }
    /**
     * Kód vytvorený pomocou AI, zdokumentované v kapitole 1.
     * */
    private void writeIndexTrie(BufferedWriter bw) throws IOException {
        LinkedList<IndexNode<T>> nodeStack = new LinkedList<>();
        LinkedList<String> pathStack = new LinkedList<>();

        nodeStack.push(this._root);
        pathStack.push("");

        while (!nodeStack.isEmpty()) {
            IndexNode<T> node = nodeStack.pop();
            String path = pathStack.pop();

            if (node instanceof InternalNode<T> internal) {
                if (internal.getRightSon() != null) {
                    nodeStack.push(internal.getRightSon());
                    pathStack.push(path + "1");
                }
                if (internal.getLeftSon() != null) {
                    nodeStack.push(internal.getLeftSon());
                    pathStack.push(path + "0");
                }
            }
            if (node instanceof ExternalNode<T> external) {
                bw.write((path.isEmpty() ? "-" : path)
                        + " " + external.getBlockIndex()
                        + " " + external.getCount()
                        + "\n");
            }
        }
    }

    public String printFile() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < this._blockCount; i++) {
            if (this._freeBlocks.contains(i))
                continue;

            Block<T> block = this.readBlock(i);
            sb.append("Block [")
                    .append(i)
                    .append("] (")
                    .append(block.getValidCount())
                    .append("/")
                    .append(this._blockFactor)
                    .append(")")
                    .append(System.lineSeparator());

            sb.append(block);
            sb.append("________________").append(System.lineSeparator());
        }
        return sb.toString();
    }


    /**
     * Inserts a new record into the file, splitting the blocks and extending the index trie when needed.
     *
     * @param record the record to insert
     * @return TRUE if the record was inserted, FALSE otherwise
     * */
    public boolean insert(T record) {
        BitSet hash = record.getHash();

        IndexNode<T> current = this._root;
        int depth = 0;
        // Get to external node
        while (current instanceof InternalNode<T> internal) {
            current = hash.get(depth) ? internal.getRightSon() : internal.getLeftSon();
            depth++;
        }
        ExternalNode<T> external = (ExternalNode<T>) current;

        // External does not point to block
        if (external.getBlockIndex() == -1) {
            int blockIndex = this.allocateBlock();
            this.writeBlock(blockIndex, List.of(record));
            external.addCount();
            external.setBlockIndex(blockIndex);

            return true;
        }

        Block<T> block = this.readBlock(external.getBlockIndex());

        // Reject duplicate hashes
        if (external.getBlockIndex() != -1) {
            for (T rec : block.getRecords()) {
                if (rec.getHash().equals(hash))
                    return false;
            }
        }

        // Block is not full
        if (external.getCount() < this._blockFactor) {
            block.addRecords(List.of(record));

            this.writeBlock(external.getBlockIndex(), block.getRecords());
            external.addCount();

            return true;
        }
        // Block is full
        List<T> allRecords = new ArrayList<>(block.getRecords());
        allRecords.add(record);

        int oldBlockIndex = external.getBlockIndex();
        ExternalNode<T> currentToRedistribute = external;

        while (true) {
            InternalNode<T> newInternal = this.externalToInternal(currentToRedistribute);
            ExternalNode<T> leftSon = (ExternalNode<T>) newInternal.getLeftSon();
            ExternalNode<T> rightSon = (ExternalNode<T>) newInternal.getRightSon();

            List<T> leftRecords = new ArrayList<>();
            List<T> rightRecords = new ArrayList<>();
            for (T rec : allRecords) {
                if (rec.getHash().get(depth))
                    rightRecords.add(rec);
                else
                    leftRecords.add(rec);
            }

            depth++; // Adding depth for possible next iteration
            if (leftRecords.isEmpty()) { // Each record went right
                currentToRedistribute = rightSon;
                continue;
            }
            if (rightRecords.isEmpty()) { // Each record went left
                currentToRedistribute = leftSon;
                continue;
            }

            leftSon.setBlockIndex(oldBlockIndex);
            rightSon.setBlockIndex(this.allocateBlock());

            leftSon.setCount(leftRecords.size());
            rightSon.setCount(rightRecords.size());

            this.writeBlock(leftSon.getBlockIndex(), leftRecords);
            this.writeBlock(rightSon.getBlockIndex(), rightRecords);

            return true;
        }
    }
    /**
     * Searches for and returns a record mathing the give 'key'.
     *
     * @param key a record instance determining the search
     * @return T the matching record if found, NULL otherwise
     * */
    public T find(T key) {
        BitSet hash = key.getHash();

        IndexNode<T> current = this._root;
        int depth = 0;

        while (current instanceof InternalNode<T> internal) {
            current = hash.get(depth) ? internal.getRightSon() : internal.getLeftSon();
            depth++;
        }
        ExternalNode<T> external = (ExternalNode<T>) current;

        if (external.getBlockIndex() == -1) {
            return null;
        }

        Block<T> block = this.readBlock(external.getBlockIndex());
        for (T rec : block.getRecords()) {
            if (rec.isEqualTo(key)) {
                return rec;
            }
        }

        return null;
    }
    /**
     * Deletes the specified record from the file and merges its siblings if needed.
     *
     * @param record the record to be deleted
     * @return TRUE if the record was deleted, FALSE otherwise
     * */
    public boolean delete(T record) {
        BitSet hash = record.getHash();

        IndexNode<T> current = this._root;
        int depth = 0;

        while (current instanceof InternalNode<T> internal) {
            current = hash.get(depth) ? internal.getRightSon() : internal.getLeftSon();
            depth++;
        }
        ExternalNode<T> extrenal = (ExternalNode<T>) current;

        if (extrenal.getBlockIndex() == -1)
            return false;

        Block<T> deletingBlock = this.readBlock(extrenal.getBlockIndex());

        List<T> records = new ArrayList<>(deletingBlock.getRecords());
        if(!records.removeIf(r -> r.isEqualTo(record)))
            return false;

        ExternalNode<T> node = extrenal;
        int blockIndex = node.getBlockIndex();
        while (node.getParent() != null) {
            InternalNode<T> parent = node.getParent();
            IndexNode<T> siblingHelper = parent.getLeftSon() == node ? parent.getRightSon() : parent.getLeftSon();

            if (!(siblingHelper instanceof ExternalNode<T> sibling))
                break;
            if (records.size() + sibling.getCount() > this._blockFactor)
                break;

            if (sibling.getBlockIndex() != -1) {
                records.addAll(this.readBlock(sibling.getBlockIndex()).getRecords());
                this.freeBlock(sibling.getBlockIndex());
            }

            ExternalNode<T> merged = new ExternalNode<>();
            this.replaceNode(parent, merged);
            node = merged;
        }

        if (records.isEmpty()) {
            this.freeBlock(blockIndex);
            node.setBlockIndex(-1);
            node.setCount(0);
        } else {
            this.writeBlock(blockIndex, records);
            node.setBlockIndex(blockIndex);
            node.setCount(records.size());
        }

        return true;
    }
    /**
     * Replaces the existing record with the updated one based on its hash.
     *
     * @param updatedRecord the updated record to replace old record
     * @return TRUE if the record was updated, FALSE otherwise
     * */
    public boolean update(T updatedRecord) {
        BitSet hash = updatedRecord.getHash();

        IndexNode<T> current = this._root;
        int depth = 0;
        while (current instanceof InternalNode<T> internal) {
            current = hash.get(depth) ? internal.getRightSon() : internal.getLeftSon();
            depth++;
        }
        ExternalNode<T> external = (ExternalNode<T>) current;

        if (external.getBlockIndex() == -1) {
            return false;
        }

        List<T> records = this.readBlock(external.getBlockIndex()).getRecords();
        for (int i = 0; i < records.size(); i++) {
            if (records.get(i).isEqualTo(updatedRecord)) {
                records.set(i, updatedRecord);
                this.writeBlock(external.getBlockIndex(), records);

                return true;
            }
        }

        return false;
    }

    /**
     * Allocates free block index.
     * */
    private int allocateBlock() {
        if (this._freeBlocks.isEmpty())
            return this._blockCount++;
        else
            return this._freeBlocks.pop();
    }
    /**
     * Frees the block indexes whiel possible and shrinks the file size.
     * */
    private void freeBlock(int index) {
        this._freeBlocks.push(index);

        Integer lastBlockIndex = this._blockCount - 1;
        while (this._freeBlocks.contains(lastBlockIndex)) {
            this._freeBlocks.remove(lastBlockIndex);
            this._blockCount--;
            lastBlockIndex = this._blockCount - 1;
        }
        try {
            this._file.setLength((long) this._blockCount * new Block<>(this._blockFactor, this._prototype).getSize());
        } catch (IOException ioex) {
            throw new IllegalStateException("Error shrinking file! ", ioex);
        }
    }

    /**
     * Writes the list of records into the file to the specified index.
     * */
    private void writeBlock(int index, List<T> records) {
        Block<T> block = new Block<>(this._blockFactor, this._prototype);
        block.addRecords(records);

        byte[] blockBytes = block.toBytes();
        try {
            this._file.seek((long)index * block.getSize());
            this._file.write(blockBytes);
        } catch (IOException ioex) {
            throw new IllegalStateException("Error writing block to file. ", ioex);
        }
    }
    /**
     * Reads the block from the file at specified index.
     * */
    private Block<T> readBlock(int index) {
        Block<T> block = new Block<>(this._blockFactor, this._prototype);

        byte[] blockBytes = new byte[block.getSize()];
        try {
            this._file.seek((long) index * block.getSize());
            this._file.readFully(blockBytes);
        } catch (IOException ioex) {
            throw new IllegalStateException("Error reading block from file. ", ioex);
        }
        block.fromBytes(blockBytes);

        return block;
    }


    private InternalNode<T> externalToInternal(ExternalNode<T> external) {
        InternalNode<T> internal = new InternalNode<>();
        ExternalNode<T> leftSon = new ExternalNode<>();
        ExternalNode<T> rightSon = new ExternalNode<>();

        internal.setLeftSon(leftSon);
        internal.setRightSon(rightSon);
        leftSon.setParent(internal);
        rightSon.setParent(internal);

        this.replaceNode(external, internal);

        return internal;
    }
    private void replaceNode(IndexNode<T> oldNode, IndexNode<T> newNode) {
        InternalNode<T> parent = oldNode.getParent();
        newNode.setParent(parent);
        if (parent == null) {
            this._root = newNode;
        } else if (parent.getLeftSon() == oldNode) {
            parent.setLeftSon(newNode);
        } else {
            parent.setRightSon(newNode);
        }
    }
}
