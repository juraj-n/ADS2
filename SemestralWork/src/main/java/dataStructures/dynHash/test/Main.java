package dataStructures.dynHash.test;

import dataStructures.dynHash.file.DynHashFile;

public class Main {
    public static void main(String[] args) {
        int blockFactor = 4;

        DynHashFile<Rec> file = new DynHashFile<>(blockFactor, "file", new Rec(-1, ""));
        file.open();

        file.printFile();

        Rec ins = new Rec(5, "InsertedRecord");
        file.insert(ins);

        file.printFile();

        Rec found = file.find(ins);
        System.out.println("Found: ");
        found.print();

//        file.delete(ins);
//        file.printFile();
        file.close();
        file.open();
        file.printFile();

        file.close();
        file.open();
        file.printFile();
    }
}
