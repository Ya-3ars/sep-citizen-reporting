package de.hwg.sep.cityreports.service;

import de.hwg.sep.cityreports.api.ApiException;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

/** Small durable allocation record; it contains no citizen report content. */
@Service
public class ReservationService {
    public record Reservation(long id, boolean submitted) {}

    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;

    public ReservationService(JdbcTemplate jdbc, PlatformTransactionManager manager) {
        this.jdbc = jdbc;
        transaction = new TransactionTemplate(manager);
    }

    public Reservation reserve(UUID requestId) {
        if (requestId == null)
            throw ApiException.invalid("clientRequestId", "Die Kennung der Meldung fehlt.");
        return transaction.execute(
                state -> {
                    var existing =
                            jdbc.query(
                                    "SELECT report_id,submitted FROM report_reservation WHERE"
                                            + " client_request_id=?",
                                    (row, index) ->
                                            new Reservation(row.getLong(1), row.getBoolean(2)),
                                    requestId);
                    if (!existing.isEmpty()) return existing.get(0);
                    Long id =
                            jdbc.queryForObject(
                                    "SELECT nextval(pg_get_serial_sequence('report','id'))",
                                    Long.class);
                    if (id == null || id > 999999)
                        throw new ApiException(
                                HttpStatus.SERVICE_UNAVAILABLE,
                                "NUMBER_RANGE_EXHAUSTED",
                                "Zurzeit können keine weiteren Tracking-IDs vergeben werden.");
                    // Concurrent reservations can consume a gap, but return the same committed ID.
                    return jdbc.queryForObject(
                            """
INSERT INTO report_reservation(client_request_id,report_id) VALUES (?,?)
ON CONFLICT (client_request_id) DO UPDATE SET client_request_id=EXCLUDED.client_request_id
RETURNING report_id,submitted
""",
                            (row, index) -> new Reservation(row.getLong(1), row.getBoolean(2)),
                            requestId,
                            id);
                });
    }

    /** Called inside the report transaction, serializing creation for this UUID. */
    public Reservation lock(UUID requestId) {
        return jdbc.queryForObject(
                "SELECT report_id,submitted FROM report_reservation WHERE client_request_id=? FOR"
                        + " UPDATE",
                (row, index) -> new Reservation(row.getLong(1), row.getBoolean(2)),
                requestId);
    }

    public void submitted(UUID requestId) {
        jdbc.update(
                "UPDATE report_reservation SET submitted=TRUE WHERE client_request_id=?",
                requestId);
    }
}
