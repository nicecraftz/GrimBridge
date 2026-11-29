package tech.nicecraftz.common;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandAllowlistTest {

    @Test
    void matchesOnTheLabelIgnoringCaseAndSlash() {
        CommandAllowlist allowlist = CommandAllowlist.parse(List.of("# comment", "", "  Ban  ", "litebans:tempban"));

        assertTrue(allowlist.isAllowed("ban Steve cheating"));
        assertTrue(allowlist.isAllowed("/BAN Steve"));
        assertTrue(allowlist.isAllowed("ban"));
        assertTrue(allowlist.isAllowed("litebans:tempban Steve 7d"));
        assertFalse(allowlist.isAllowed("banip Steve"));
        assertFalse(allowlist.isAllowed("lpb user Steve permission set *"));
        assertFalse(allowlist.isAllowed("comment"));
        assertFalse(allowlist.isAllowed("   "));
        assertEquals(2, allowlist.size());
    }

    @Test
    void wildcardAllowsEverything() {
        CommandAllowlist allowlist = CommandAllowlist.parse(List.of("*"));

        assertTrue(allowlist.allowsEverything());
        assertTrue(allowlist.isAllowed("anything at all"));
        assertFalse(allowlist.isAllowed(""));
    }

    @Test
    void createsDefaultFileOnFirstLoad(@TempDir Path dir) throws IOException {
        Path dataDirectory = dir.resolve("GrimBridge");

        CommandAllowlist allowlist = CommandAllowlist.load(dataDirectory);

        assertTrue(Files.exists(dataDirectory.resolve(CommandAllowlist.FILE_NAME)));
        assertTrue(allowlist.isAllowed("ban Steve"));
        assertTrue(allowlist.isAllowed("kick Steve"));
        assertFalse(allowlist.isAllowed("op Steve"));
        assertFalse(allowlist.allowsEverything());
    }

    @Test
    void keepsTheUsersExistingFile(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve(CommandAllowlist.FILE_NAME), "customban\n");

        CommandAllowlist allowlist = CommandAllowlist.load(dir);

        assertTrue(allowlist.isAllowed("customban Steve"));
        assertFalse(allowlist.isAllowed("ban Steve"));
    }
}
