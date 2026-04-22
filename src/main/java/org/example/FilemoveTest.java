package org.example;

import java.io.File;
import java.io.IOException;

import org.apache.commons.io.FileUtils;

public class FilemoveTest {

    public static void main(String[] args) throws IOException {

        File origin = new File("C:/Megaware/InstallJars/test.log");
        File rename = new File("C:/Megaware/InstallJars/test_move.log");

        FileUtils.moveFile(origin, rename);
    }
}
