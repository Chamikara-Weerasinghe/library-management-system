package com.chamikara.librarymanagement.util;

public final class MembershipNumberGenerator {

    private MembershipNumberGenerator() {
    }

    public static String generate(Long maxId) {
        long nextId = maxId + 1;
        return String.format("MEM-%05d", nextId);
    }
}
