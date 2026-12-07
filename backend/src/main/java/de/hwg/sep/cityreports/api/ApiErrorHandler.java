package de.hwg.sep.cityreports.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;

@RestControllerAdvice
public class ApiErrorHandler {
    private static final Logger LOG = LoggerFactory.getLogger(ApiErrorHandler.class);

    public record ErrorBody(String code, String message, Map<String, String> fieldErrors) {
        public ErrorBody {
            fieldErrors = Map.copyOf(fieldErrors);
        }
    }

    private ResponseEntity<ErrorBody> response(
            HttpStatus status, String code, String message, Map<String, String> fields) {
        return ResponseEntity.status(status).body(new ErrorBody(code, message, fields));
    }

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ErrorBody> application(ApiException e) {
        return response(e.status, e.code, e.getMessage(), e.fields);
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class,
        MissingServletRequestPartException.class,
        MissingServletRequestParameterException.class,
        MultipartException.class
    })
    ResponseEntity<ErrorBody> invalid(Exception e) {
        return response(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                "Bitte prüfen Sie die übermittelten Angaben.",
                Map.of());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    ResponseEntity<ErrorBody> tooLarge(Exception e) {
        return response(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "PHOTO_TOO_LARGE",
                "Das Foto darf höchstens 5 MiB groß sein.",
                Map.of("photo", "Bitte wählen Sie ein kleineres Foto."));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<ErrorBody> unsupported(Exception e) {
        return response(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "UNSUPPORTED_MEDIA_TYPE",
                "Dieses Datenformat wird nicht unterstützt.",
                Map.of());
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ResponseEntity<ErrorBody> conflict(Exception e) {
        return application(ApiException.conflict());
    }

    @ExceptionHandler({
        DataAccessResourceFailureException.class,
        CannotCreateTransactionException.class
    })
    ResponseEntity<ErrorBody> unavailable(Exception e) {
        LOG.warn("Database unavailable", e);
        return response(
                HttpStatus.SERVICE_UNAVAILABLE,
                "DATABASE_UNAVAILABLE",
                "Der Dienst ist vorübergehend nicht erreichbar. Bitte versuchen Sie es erneut.",
                Map.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ErrorBody> notFound(Exception e) {
        return response(
                HttpStatus.NOT_FOUND,
                "NOT_FOUND",
                "Die angeforderte Seite ist nicht vorhanden.",
                Map.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<ErrorBody> wrongMethod(Exception e) {
        return response(
                HttpStatus.METHOD_NOT_ALLOWED,
                "METHOD_NOT_ALLOWED",
                "Diese Aktion wird hier nicht unterstützt.",
                Map.of());
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorBody> unexpected(Exception e) {
        if (DatabaseFailures.unavailable(e)) return unavailable(e);
        LOG.error("Unexpected API failure", e);
        return response(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_ERROR",
                "Die Aktion konnte nicht bestätigt werden. Bitte versuchen Sie es erneut.",
                Map.of());
    }
}
