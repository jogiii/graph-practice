package com.practice.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class FileLinesReader {

    private FileLinesReader() {
    }

    /**
     * Reads all lines of a UTF-8 text file.
     *
     * @throws UncheckedIOException if the file cannot be read
     */
    public static List<String> readLines(Path path) {
        Objects.requireNonNull(path, "path cannot be null");
        try {
            return Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read file: " + path, e);
        }
    }

    /**
     * Same result, written with an explicit BufferedReader loop and
     * try-with-resources (useful when you need to process line by line).
     */
    public static List<String> readLinesBuffered(Path path) {
        Objects.requireNonNull(path, "path cannot be null");
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read file: " + path, e);
        }
        return List.copyOf(lines);
    }

    // ---- Large files: read one line at a time, never the whole file ----

    /** Handles each line as it is read. Memory use stays small for any file size. */
    public static void forEachLine(Path path, Consumer<String> action) {
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                action.accept(line);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read file: " + path, e);
        }
    }

    /** Reads all lines into a list using Files.lines (whole file ends up in memory). */
    public static List<String> readLinesStream(Path path) {
        try (Stream<String> lines = Files.lines(path, StandardCharsets.UTF_8)) {
            return lines.collect(Collectors.toList());
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read file: " + path, e);
        }
    }
}

