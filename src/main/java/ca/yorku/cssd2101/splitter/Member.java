package ca.yorku.cssd2101.splitter;

import java.util.Locale;

/**
 * Represents a member identified by their name.
 * Names are trimmed and compared without regard to capitalization.
 *
 * @param name the member's name
 */
public record Member(String name) {

    /**
     * Validates and normalizes the member's name.
     *
     * @throws NullPointerException if the name is null
     * @throws IllegalArgumentException if the name is blank or contains only digits
     */
    public Member {
        if (name == null) {
            throw new NullPointerException("name must not be null");
        }

        name = name.strip();

        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }

        if (name.matches("\\d+")) {
            throw new IllegalArgumentException("name cannot contain only digits");
        }
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Member member)) return false;
        return name.toLowerCase(Locale.ROOT).equals(member.name.toLowerCase(Locale.ROOT));
    }

    @Override
    public int hashCode() {
        return name.toLowerCase(Locale.ROOT).hashCode();
    }
}
