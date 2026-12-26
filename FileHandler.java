package dao;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;

/** The only class that touches the disk. */
public class FileHandler {
    private final File folder;

    public FileHandler(String folderName) {
        folder = new File(folderName);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new UncheckedIOException(new IOException("Cannot create folder " + folderName));
        }
    }

    private File file(String name) {
        File f = new File(folder, name);
        try {
            f.createNewFile(); // does nothing if the file already exists
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return f;
    }

    public List<String> readLines(String name) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file(name), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) lines.add(line);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return lines;
    }

    /** Turns each line into an object. Damaged lines are reported and skipped, never deleted. */
    public <T> List<T> load(String name, int fields, Function<String[], T> parser) {
        List<T> items = new ArrayList<>();
        for (String line : readLines(name)) {
            String[] parts = line.split("\\|", -1);
            try {
                if (parts.length != fields) throw new IllegalArgumentException("wrong field count");
                items.add(parser.apply(parts));
            } catch (RuntimeException e) {
                System.out.println("Warning: skipped a damaged line in " + name);
            }
        }
        return items;
    }

    public void append(String name, String line) {
        List<String> lines = readLines(name);
        lines.add(line);
        writeAll(name, lines);
    }

    /** Replaces the line that starts with this ID. Pass null to delete it. */
    public void replace(String name, String id, String newLine) {
        List<String> result = new ArrayList<>();
        for (String line : readLines(name)) {
            if (!line.startsWith(id + "|")) result.add(line);
            else if (newLine != null) result.add(newLine);
        }
        writeAll(name, result);
    }

    /** Writes to a temporary file first, so a crash cannot leave a half-written file. */
    private void writeAll(String name, List<String> lines) {
        File target = file(name);
        File temp = new File(folder, name + ".tmp");
        try {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(temp, StandardCharsets.UTF_8))) {
                for (String line : lines) {
                    writer.write(line);
                    writer.newLine();
                }
            }
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Next free ID, for example PAT004. */
    public String nextId(String name, String prefix) {
        int highest = 0;
        for (String line : readLines(name)) {
            String id = line.split("\\|", 2)[0];
            if (id.matches(prefix + "\\d{1,9}")) {
                highest = Math.max(highest, Integer.parseInt(id.substring(prefix.length())));
            }
        }
        return String.format("%s%03d", prefix, highest + 1);
    }
}
