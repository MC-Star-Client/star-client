package dev.performanceclient.benchmark;

import java.nio.file.*;
import java.io.*;

public final class PhaseCsvWriter {
    public static Path append(Path file, BenchmarkService.Mode mode, int runNumber, PhaseProfiler.Snapshot profile) throws IOException {
        Files.createDirectories(file.getParent());
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(String.format("%s,%d,%d\n", mode, runNumber, profile.frames()));
        }
        return file;
    }
}
