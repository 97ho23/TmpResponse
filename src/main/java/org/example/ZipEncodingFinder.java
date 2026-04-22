package org.example;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Enumeration;

import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipFile;

public class ZipEncodingFinder {

    private static boolean isBrokenFileName(String name) {
        return name.contains("�")
               || !name.matches("^[\\p{Print}]+$");
    }

    public static void main(String[] args) throws IOException {

        Path path = Paths.get("C:\\Users\\YOON\\Downloads\\zipTest");
        File outputDir = new File(path.toAbsolutePath().toString());
        if (!outputDir.exists()) {
            throw new IOException("Failed to create output directory: " + outputDir.getAbsolutePath());
        }

        File[] files = outputDir.listFiles();
        for (File file : files) {
            System.out.println("["+ file.getName() + "] zip File list @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@");

            // 1차 시도: UTF-8
            Enumeration<ZipArchiveEntry> entries;
            // try (ZipFile zf = new ZipFile(file, "CP949")) {
            try (ZipFile zf = new ZipFile(file, "UTF-8")) {
                entries = zf.getEntries();
                while (entries.hasMoreElements()) {
                    ZipArchiveEntry entry = entries.nextElement();
                    String fileName = entry.getName();
                    boolean isUtf8 = entry.getGeneralPurposeBit().usesUTF8ForNames();
                    boolean isBrokenFileName = fileName.contains("�");
                    boolean isControlCharFileName = fileName.chars().anyMatch(Character::isISOControl);
                    boolean isIllegalFileName = fileName.matches(".*[<>:\"/\\\\|?*].*");
                    System.out.println(fileName + "\t\t isUtf8 : " + isUtf8 + "\t isBrokenFileName: " + isBrokenFileName +
                                       "\t isControlCharFileName: " + isControlCharFileName + "\t isIllegalFileName: " +
                                       isIllegalFileName);
                }
            }
        }

    }
}
