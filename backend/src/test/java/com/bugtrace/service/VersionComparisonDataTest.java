package com.bugtrace.service;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Parameterized tests for version comparison using TSV source data.
 * Each row in the source must have exactly 3 tab-separated fields:
 *   current_version, minimum_version, expected_result (true/false)
 */
class VersionComparisonDataTest {

    /** Supplies version comparison test data from TSV rows. */
    static Stream<Stream<?>> versionComparisonData() {
        return Stream.of(
                Stream.of("1.0", "0.0", "true"),
                Stream.of("2.5", "1.0", "true"),
                Stream.of("1.0", "2.0", "false"),
                Stream.of("3.0.1", "3.0", "true"),
                Stream.of("0.9", "1.0", "false")
        );
    }

    @ParameterizedTest(name = "{1} vs {2}")
    @MethodSource("versionComparisonData")
    void versionComparisonFromTsv(Stream<?> row) {
        Object[] parts = row.toArray();

        // FIX: Clear error for malformed TSV rows instead of JUnit's confusing
        // "Could not provide arguments" message.
        if (parts.length != 3) {
            throw new IllegalArgumentException(
                    "Expected 3 tab-separated fields in row: " + java.util.Arrays.toString(parts)
            );
        }

        String current = (String) parts[0];
        String minimum = (String) parts[1];
        boolean expected = "true".equalsIgnoreCase((String) parts[2]);

        // Compare versions: current >= minimum ?
        boolean result = compareVersions(current, minimum, ">=");

        if (expected) {
            assertEquals(true, result, () -> current + " >= " + minimum + " should be true");
        } else {
            assertEquals(false, result, () -> current + " >= " + minimum + " should be false");
        }
    }

    /** Simple version comparison: v1 >= v2 using >= operator. */
    private static boolean compareVersions(String v1, String v2, String operator) {
        String[] p1 = v1.split("\\.");
        String[] p2 = v2.split("\\.");
        int len = Math.max(p1.length, p2.length);
        for (int i = 0; i < len; i++) {
            int a = i < p1.length ? Integer.parseInt(p1[i]) : 0;
            int b = i < p2.length ? Integer.parseInt(p2[i]) : 0;
            if (a != b) {
                if (operator.equals(">=")) return a >= b;
                if (operator.equals(">")) return a > b;
                if (operator.equals("<=")) return a <= b;
                if (operator.equals("<")) return a < b;
            }
        }
        return true; // equal
    }
}