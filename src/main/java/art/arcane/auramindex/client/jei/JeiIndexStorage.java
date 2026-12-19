package art.arcane.auramindex.client.jei;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.zip.GZIPInputStream;

record JeiIndexStorage(long version, int parts) {
    static JeiIndexStorage read(Path directory) throws IOException {
        try (var reader = Files.newBufferedReader(directory.resolve("manifest.json"))) {
            var manifest = new Gson().fromJson(reader, JeiIndexStorage.class);
            if (manifest == null || manifest.version <= 0 || manifest.parts < 1 || manifest.parts > 128) {
                throw new IOException("Invalid Auram JEI manifest");
            }
            return manifest;
        } catch (JsonParseException failure) {
            throw new IOException("Cannot decode Auram JEI manifest", failure);
        }
    }

    DataInputStream open(Path directory) throws IOException {
        var streams = new ArrayList<InputStream>();
        try {
            for (int part = 0; part < parts; part++) {
                streams.add(Files.newInputStream(directory.resolve(part + ".part")));
            }
            var sequence = new SequenceInputStream(Collections.enumeration(streams));
            return new DataInputStream(new GZIPInputStream(new BufferedInputStream(sequence)));
        } catch (IOException | RuntimeException failure) {
            for (var stream : streams) {
                try { stream.close(); } catch (IOException error) { failure.addSuppressed(error); }
            }
            throw failure;
        }
    }
}
