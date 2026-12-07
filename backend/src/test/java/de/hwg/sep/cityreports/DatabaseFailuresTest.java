package de.hwg.sep.cityreports;

import static org.assertj.core.api.Assertions.*;

import de.hwg.sep.cityreports.api.DatabaseFailures;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;

class DatabaseFailuresTest {
    @Test
    void recognizesTerminatedOrClosedConnectionsInsideRollbackErrors() {
        assertThat(
                        DatabaseFailures.unavailable(
                                new RuntimeException(new SQLException("terminated", "57P01"))))
                .isTrue();
        assertThat(
                        DatabaseFailures.unavailable(
                                new RuntimeException(new SQLException("connection lost", "08006"))))
                .isTrue();
        assertThat(
                        DatabaseFailures.unavailable(
                                new RuntimeException(new SQLException("Connection is closed"))))
                .isTrue();
    }

    @Test
    void doesNotMisclassifyIntegrityOrProgrammingFailures() {
        assertThat(DatabaseFailures.unavailable(new SQLException("duplicate", "23505"))).isFalse();
        assertThat(DatabaseFailures.unavailable(new IllegalStateException("Connection is closed")))
                .isFalse();
    }

    @Test
    void followsSuppressedErrorsAndAvoidsCauseCycles() {
        var first = new RuntimeException();
        var second = new RuntimeException(first);
        first.initCause(second);
        assertThat(DatabaseFailures.unavailable(first)).isFalse();
        second.addSuppressed(new SQLException("down", "08001"));
        assertThat(DatabaseFailures.unavailable(first)).isTrue();
    }
}
