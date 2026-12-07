package de.hwg.sep.cityreports.service;

import de.hwg.sep.cityreports.api.ApiException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;

@Service
public class PhotoService {
    public static final int MAX_BYTES = 5 * 1024 * 1024;

    public record ValidatedPhoto(String mimeType, byte[] bytes) {
        public ValidatedPhoto {
            bytes = bytes.clone();
        }

        @Override
        public byte[] bytes() {
            return bytes.clone();
        }
    }

    public ValidatedPhoto validate(MultipartFile file) {
        if (file == null) return null;
        if (file.getSize() > MAX_BYTES)
            throw new ApiException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "PHOTO_TOO_LARGE",
                    "Das Foto darf höchstens 5 MiB groß sein.");
        if (file.isEmpty()) throw ApiException.invalid("photo", "Die ausgewählte Datei ist leer.");
        String claimed = file.getContentType();
        if (!"image/jpeg".equals(claimed) && !"image/png".equals(claimed)) throw unsupported();
        try {
            byte[] bytes = file.getBytes();
            try (var stream = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
                var readers = ImageIO.getImageReaders(stream);
                if (!readers.hasNext())
                    throw ApiException.invalid("photo", "Das Foto konnte nicht gelesen werden.");
                ImageReader reader = readers.next();
                try {
                    reader.setInput(stream, true, true);
                    String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                    String actual =
                            switch (format) {
                                case "jpeg", "jpg" -> "image/jpeg";
                                case "png" -> "image/png";
                                default -> "unsupported";
                            };
                    if (!actual.equals(claimed)) throw unsupported();
                    int width = reader.getWidth(0), height = reader.getHeight(0);
                    if (width <= 0
                            || height <= 0
                            || width > 4096
                            || height > 4096
                            || (long) width * height > 12_000_000)
                        throw ApiException.invalid(
                                "photo",
                                "Das Foto darf höchstens 4096 Pixel pro Seite und 12 Megapixel"
                                        + " haben.");
                    var decoded = reader.read(0);
                    if (decoded == null)
                        throw ApiException.invalid(
                                "photo", "Das Foto konnte nicht gelesen werden.");
                    decoded.flush();
                    return new ValidatedPhoto(actual, bytes);
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            throw ApiException.invalid("photo", "Das Foto ist beschädigt oder nicht lesbar.");
        }
    }

    private ApiException unsupported() {
        return new ApiException(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "UNSUPPORTED_MEDIA_TYPE",
                "Bitte wählen Sie ein Foto im JPEG- oder PNG-Format mit passendem Dateityp.");
    }
}
