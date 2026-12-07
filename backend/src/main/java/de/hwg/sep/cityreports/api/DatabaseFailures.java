package de.hwg.sep.cityreports.api;

import java.sql.*;
import java.util.*;

/** Recognizes connection loss even when a rollback exception masks the original query. */
public final class DatabaseFailures {
    private DatabaseFailures() {}

    public static boolean unavailable(Throwable error) {
        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        Deque<Throwable> pending = new ArrayDeque<>();
        pending.add(error);
        while (!pending.isEmpty()) {
            Throwable current = pending.remove();
            if (!seen.add(current)) continue;
            if (current instanceof SQLException sql) {
                String state = sql.getSQLState();
                if (sql instanceof SQLTransientConnectionException
                        || sql instanceof SQLNonTransientConnectionException
                        || (state != null
                                && (state.startsWith("08")
                                        || Set.of("57P01", "57P02", "57P03").contains(state))))
                    return true;
                // Hikari's closed-connection proxy has no SQLState on rollback.
                if (state == null && "Connection is closed".equals(sql.getMessage())) return true;
                if (sql.getNextException() != null) pending.add(sql.getNextException());
            }
            if (current.getCause() != null) pending.add(current.getCause());
            Collections.addAll(pending, current.getSuppressed());
        }
        return false;
    }
}
