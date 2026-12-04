package s2RandTest;

import dynamicHashFile.file.DynHashFile;
import misc.TestRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import misc.TestConstants;
import org.junit.jupiter.api.Test;
import poiApp.AppConstants;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class RandomTest {
    private final long seed = System.nanoTime();
    private final Random generator = new Random(this.seed);
    private DynHashFile<TestRecord> dynHashFile = new DynHashFile<>(TestConstants.BLOCK_FACTOR, TestConstants.TEST_DIR + "file", new TestRecord());

    @BeforeEach
    public void consolePrint() throws IOException {
        System.out.println("************************");
        System.out.println("         [TEST]         ");
        System.out.println("************************");
        System.out.println("SEED:. . " + this.seed + "L");
        System.out.println("OPERATION COUNT: " + TestConstants.NUMBER_OF_OPERATIONS);
        System.out.println("************************");

        Files.createDirectories(Path.of(TestConstants.TEST_DIR));
    }
    @Test
    public void testInsertFindDelete() {
        this.dynHashFile.open();

        int insertCount = 0;
        int findCount = 0;
        int deleteCount = 0;
        int updateCount = 0;

        List<TestRecord> inserted = new ArrayList<>();
        for (int i = 0; i < TestConstants.NUMBER_OF_OPERATIONS; i++) {

            double prob = generator.nextDouble(100);
            if (prob < 25.0) {
                insertCount++;
                this.insertRandomRecord(this.dynHashFile, inserted);
            } else if (prob < 50.0) {
                findCount++;
                this.findRandomRecord(this.dynHashFile, inserted);
            } else if (prob < 75.0) {
                deleteCount++;
                this.deleteRandomRecord(this.dynHashFile, inserted);
            } else {
                updateCount++;
                this.updateRandomRecord(this.dynHashFile, inserted);
            }
        }

        System.out.println(this.dynHashFile.printFile());
        this.dynHashFile.close();

        System.out.println("[INSERT] " + insertCount);
        System.out.println("[ FIND ] " + findCount);
        System.out.println("[DELETE] " + deleteCount);
        System.out.println("[UPDATE] " + updateCount);
    }

    private void insertRandomRecord(DynHashFile<TestRecord> file, List<TestRecord> inserted) {
        TestRecord tr = new TestRecord();
        tr.id = generator.nextInt();
        tr.name = "" + generator.nextInt();

        if (file.insert(tr))
            inserted.add(tr);
    }
    private void findRandomRecord(DynHashFile<TestRecord> file, List<TestRecord> inserted) {
        if (!inserted.isEmpty()) {
            TestRecord expected = inserted.get(generator.nextInt(inserted.size()));

            //this.dynHashFile.printFile();

            TestRecord found = file.find(expected);

            assertTrue(found.isEqualTo(expected), "Found is not equal to expected!");
        }
    }
    private void deleteRandomRecord(DynHashFile<TestRecord> file, List<TestRecord> inserted) {
        if (!inserted.isEmpty()) {
            TestRecord toDelete = inserted.get(generator.nextInt(inserted.size()));
            if (file.delete(toDelete))
                inserted.remove(toDelete);

            TestRecord found = file.find(toDelete);

            assertNull(found, "Deleted has been found!");
        }
    }
    private void updateRandomRecord(DynHashFile<TestRecord> file, List<TestRecord> inserted) {
        if (!inserted.isEmpty()) {
            int index = generator.nextInt(inserted.size());
            String newName = "U-" + generator.nextInt();

            TestRecord original = inserted.get(index);
            TestRecord updated = new TestRecord(original.id, newName);

            boolean isUpdated = file.update(updated);
            assertTrue(isUpdated, "Update did not succeed for existing item!");

            inserted.set(index, updated);

            TestRecord found = file.find(updated);
            assertNotNull(found, "Updated was not found!");
            assertEquals(newName, found.name, "Item was not updated!");
        }
    }

    @Test
    public void testDuplicateRecordInsert() {
        DynHashFile<TestRecord> file = new DynHashFile<>(TestConstants.BLOCK_FACTOR, TestConstants.TEST_DIR + "duplFile", new TestRecord());
        file.open();

        TestRecord rec1 = new TestRecord();
        rec1.id = 4;
        rec1.name = "" + generator.nextInt();

        TestRecord rec2 = new TestRecord();
        rec2.id = 4;
        rec2.name = "" + generator.nextInt();

        assertTrue(file.insert(rec1));
        assertFalse(file.insert(rec2));

        file.close();
    }
}
