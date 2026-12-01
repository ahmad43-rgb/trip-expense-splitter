package ca.yorku.cssd2101.splitter;

import java.util.Locale;

public record Member(String name) {

    public Member {
        if (name == null) {
            throw new NullPointerException("name must not be null");
        }
        if (name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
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