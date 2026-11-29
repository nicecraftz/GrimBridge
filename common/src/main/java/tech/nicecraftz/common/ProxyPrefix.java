package tech.nicecraftz.common;

import java.util.Locale;
import java.util.Optional;

/**
 * Recognises Grim punishment commands meant for the proxy, e.g. {@code proxy:ban %player% cheating}.
 */
public final class ProxyPrefix {
    private final String prefix;

    public ProxyPrefix(String prefix) {
        if (prefix == null || prefix.isBlank()) {
            throw new IllegalArgumentException("The proxy prefix can't be empty");
        }
        this.prefix = prefix.strip().toLowerCase(Locale.ROOT);
    }

    /**
     * @return the command to run on the proxy with the prefix removed (possibly empty), or empty if
     *         the Grim command doesn't start with the prefix and should run on the backend as usual
     */
    public Optional<String> strip(String grimCommand) {
        String trimmed = grimCommand.strip();
        if (!trimmed.regionMatches(true, 0, prefix, 0, prefix.length())) {
            return Optional.empty();
        }
        return Optional.of(trimmed.substring(prefix.length()).strip());
    }

    @Override
    public String toString() {
        return prefix;
    }
}
