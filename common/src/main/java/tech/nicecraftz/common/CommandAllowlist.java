package tech.nicecraftz.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The commands the proxy is willing to run for a backend server, matched on the command label
 * (the first word, case-insensitive). A line containing only {@code *} allows every command.
 */
public final class CommandAllowlist {
    public static final String FILE_NAME = "allowed-commands.txt";

    static final String DEFAULT_FILE = """
            # Commands that backend servers are allowed to run on this proxy through GrimBridge.
            # One command label per line (the first word of the command, without "/"). Matching ignores case.
            # Anything not listed here is refused and logged, so a compromised backend or a rogue
            # backend plugin can't use the GrimBridge channel to run arbitrary proxy console commands.
            #
            # Add the commands your punishment plugin uses, including namespaced forms (e.g. litebans:ban)
            # if your Grim config uses them. A line containing only * allows every command (not recommended).
            ban
            tempban
            ipban
            tempipban
            banip
            kick
            mute
            tempmute
            warn
            """;

    private final Set<String> labels;
    private final boolean allowAll;

    private CommandAllowlist(Set<String> labels, boolean allowAll) {
        this.labels = labels;
        this.allowAll = allowAll;
    }

    /** Loads {@value FILE_NAME} from the data directory, creating it with the defaults if it doesn't exist. */
    public static CommandAllowlist load(Path dataDirectory) throws IOException {
        Path file = dataDirectory.resolve(FILE_NAME);
        if (Files.notExists(file)) {
            Files.createDirectories(dataDirectory);
            Files.writeString(file, DEFAULT_FILE);
        }
        return parse(Files.readAllLines(file));
    }

    public static CommandAllowlist parse(List<String> lines) {
        Set<String> labels = lines.stream()
                .map(String::strip)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .map(line -> line.toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());
        return new CommandAllowlist(labels, labels.contains("*"));
    }

    public boolean isAllowed(String command) {
        String label = labelOf(command);
        return label != null && (allowAll || labels.contains(label));
    }

    public boolean allowsEverything() {
        return allowAll;
    }

    public int size() {
        return labels.size();
    }

    static String labelOf(String command) {
        String trimmed = command.strip();
        if (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1);
        }
        int space = trimmed.indexOf(' ');
        String label = space == -1 ? trimmed : trimmed.substring(0, space);
        return label.isEmpty() ? null : label.toLowerCase(Locale.ROOT);
    }
}
