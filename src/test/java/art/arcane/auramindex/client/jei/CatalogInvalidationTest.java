package art.arcane.auramindex.client.jei;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class CatalogInvalidationTest {
    @Test
    public void reloadRejectsStaleCatalogAndAdvancesBindingGeneration() throws Exception {
        var rows = Map.of(new JeiSearchDocuments.Id("item", "auram:gear"), Map.of('@', Set.of("auram")));
        var bytes = new ByteArrayOutputStream();
        JeiSearchDocuments.write(new DataOutputStream(bytes), "before", rows);
        assertEquals(rows, JeiSearchDocuments.read(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())), "before"));
        assertThrows(IOException.class, () -> JeiSearchDocuments.read(
                new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())), "after"));
        long previous = JeiSearchCatalog.revision();
        JeiSearchCatalog.invalidate();
        assertNull(JeiSearchCatalog.prepared());
        assertEquals(previous + 1, JeiSearchCatalog.revision());
        JeiSearchCatalog.invalidate();
        assertEquals(previous + 2, JeiSearchCatalog.revision());
    }
}
