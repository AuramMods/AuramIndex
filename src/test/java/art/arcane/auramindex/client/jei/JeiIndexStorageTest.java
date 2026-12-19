package art.arcane.auramindex.client.jei;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.Arrays;
import java.util.zip.GZIPOutputStream;

import static org.junit.Assert.*;

public class JeiIndexStorageTest {
    @Rule public TemporaryFolder temp = new TemporaryFolder();

    private Path catalog() throws IOException {
        Path directory = temp.newFolder().toPath();
        Files.writeString(directory.resolve("manifest.json"), "{\"version\":2133,\"parts\":2}");
        var output = new ByteArrayOutputStream();
        try (var gzip = new GZIPOutputStream(output)) {
            gzip.write(new byte[65536]);
        }
        byte[] bytes = output.toByteArray();
        Files.write(directory.resolve("0.part"), Arrays.copyOf(bytes, 13));
        Files.write(directory.resolve("1.part"), Arrays.copyOfRange(bytes, 13, bytes.length));
        return directory;
    }

    @Test public void versionComesOnlyFromPackAndReadsNeverWrite() throws IOException {
        Path directory = catalog();
        var original = FileTime.fromMillis(1000000000L);
        for (String file : new String[]{"0.part", "1.part", "manifest.json"}) {
            Files.setLastModifiedTime(directory.resolve(file), original);
        }
        for (int attempt = 0; attempt < 2; attempt++) {
            var manifest = JeiIndexStorage.read(directory);
            assertEquals(2133L, manifest.version());
            try (var input = manifest.open(directory)) {
                assertArrayEquals(new byte[65536], input.readAllBytes());
            }
        }
        try (var files = Files.list(directory)) {
            var paths = files.toList();
            assertEquals(3, paths.size());
            for (var path : paths) assertEquals(original, Files.getLastModifiedTime(path));
        }
        Files.writeString(directory.resolve("manifest.json"), "{\"version\":3000,\"parts\":2}");
        assertEquals(3000L, JeiIndexStorage.read(directory).version());
    }

    @Test public void missingOrTruncatedPartsFailDuringRead() throws IOException {
        Path directory = catalog();
        var manifest = JeiIndexStorage.read(directory);
        Path last = directory.resolve("1.part");
        byte[] bytes = Files.readAllBytes(last);
        Files.write(last, Arrays.copyOf(bytes, bytes.length - 1));
        assertThrows(IOException.class, () -> {
            try (var input = manifest.open(directory)) { input.readAllBytes(); }
        });
        Files.delete(last);
        assertThrows(IOException.class, () -> manifest.open(directory));
        Files.delete(directory.resolve("manifest.json"));
        assertThrows(IOException.class, () -> JeiIndexStorage.read(directory));
    }
}
