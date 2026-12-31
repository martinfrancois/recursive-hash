package com.martinfrancois.recursivehash;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class App {

    static final String EXTENSION = ".arw";
    static final String OUTPUT_FILE = "hashes.txt";
    static final String USAGE = "Usage: java -jar recursive-hash.jar <directory>";

    public static void main(String[] args) throws IOException {
        int exitCode = run(args, System.err);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    static int run(String[] args, PrintStream err) throws IOException {
        if (args.length != 1) {
            err.println(USAGE);
            return 2;
        }
        List<Path> files;
        try (Stream<Path> paths = Files.walk(Path.of(args[0]))) {
            files = paths.filter(Files::isRegularFile)
                    .filter(App::hasRawExtension)
                    .toList();
        }
        String pathsAndHashes = files.parallelStream()
                .map(App::formatHash)
                .collect(Collectors.joining("\n"));

        Files.writeString(Paths.get(OUTPUT_FILE), pathsAndHashes);
        return 0;
    }

    private static boolean hasRawExtension(Path path) {
        return path.getFileName().toString().toLowerCase().endsWith(EXTENSION);
    }

    private static String formatHash(Path path) {
        Path parent = path.getParent();
        return (parent == null ? "." : parent) + "\t" + path.getFileName() + "\t" + HashFile.getHash(path);
    }
}
