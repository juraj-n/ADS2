package s2RandTest;

import dynamicHashFile.file.DynHashFile;
import misc.TestRecord;
import org.junit.jupiter.api.BeforeEach;
import misc.TestConstants;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RandomTest {
    private final long seed = System.nanoTime();
    private final Random generator = new Random(this.seed);
    private DynHashFile<TestRecord> dynHashFile = new DynHashFile<>(TestConstants.BLOCK_FACTOR, "file", new TestRecord());

    @BeforeEach
    public void consolePrint() {
        System.out.println("************************");
        System.out.println("         [TEST]         ");
        System.out.println("************************");
        System.out.println("SEED:. . " + this.seed + "L");
        System.out.println("OPERATION COUNT: " + TestConstants.NUMBER_OF_OPERATIONS);
        System.out.println("************************");
    }
    @Test
    public void testInsertFindDelete() {
        this.dynHashFile.open();

        int insertCount = 0;
        int findCount = 0;
        int deleteCount = 0;

        List<TestRecord> inserted = new ArrayList<>();
        for (int i = 0; i < TestConstants.NUMBER_OF_OPERATIONS; i++) {

            double prob = generator.nextDouble(100);
            if (prob < 33.3) {
                insertCount++;
                this.insertRandomKeys(this.dynHashFile, inserted);
            } else if (prob < 66.6) {
                findCount++;
                this.findRandomKeys(this.dynHashFile, inserted);
            } else {
                deleteCount++;
                this.deleteRandomKey(this.dynHashFile, inserted);
            }
        }

        System.out.println(this.dynHashFile.printFile());
        this.dynHashFile.close();

        System.out.println("[INSERT] " + insertCount);
        System.out.println("[ FIND ] " + findCount);
        System.out.println("[DELETE] " + deleteCount);
    }

    private void insertRandomKeys(DynHashFile<TestRecord> file, List<TestRecord> inserted) {
        TestRecord tr = new TestRecord();
        tr.id = generator.nextInt();
        tr.name = "" + generator.nextInt();

        if (file.insert(tr))
            inserted.add(tr);
    }
    private void findRandomKeys(DynHashFile<TestRecord> file, List<TestRecord> inserted) {
        if (!inserted.isEmpty()) {
            TestRecord expected = inserted.get(generator.nextInt(inserted.size()));

            //this.dynHashFile.printFile();

            TestRecord found = file.find(expected);

            assertTrue(found.isEqualTo(expected), "Found is not equal to expected!");
        }
    }
    private void deleteRandomKey(DynHashFile<TestRecord> file, List<TestRecord> inserted) {
        if (!inserted.isEmpty()) {
            TestRecord toDelete = inserted.get(generator.nextInt(inserted.size()));
            if (file.delete(toDelete))
                inserted.remove(toDelete);

            TestRecord found = file.find(toDelete);

            assertNull(found, "Deleted has been found!");
        }
    }

    @Test
    public void testDuplicateKeyInsert() {
        DynHashFile<TestRecord> file = new DynHashFile<>(TestConstants.BLOCK_FACTOR, "duplFile", new TestRecord());
        file.open();

        TestRecord rec = new TestRecord();
        rec.id = 4;
        rec.name = "" + generator.nextInt();

        if (file.insert(rec))
            System.out.println("TestRecord with ID: 4 & BitSet: {2} inserted.");
        if (file.insert(rec))
            System.out.println("Second TestRecord with ID: 4 & BitSet: {2} inserted.");

        file.close();
    }
}
