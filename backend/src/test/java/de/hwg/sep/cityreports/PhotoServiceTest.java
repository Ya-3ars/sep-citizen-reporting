package de.hwg.sep.cityreports;

import static org.assertj.core.api.Assertions.*;

import de.hwg.sep.cityreports.api.ApiException;
import de.hwg.sep.cityreports.service.PhotoService;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;

import javax.imageio.ImageIO;

class PhotoServiceTest {
    final PhotoService service = new PhotoService();

    static byte[] image(String format, int width, int height) throws Exception {
        var image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        var output = new ByteArrayOutputStream();
        ImageIO.write(image, format, output);
        image.flush();
        return output.toByteArray();
    }

    MockMultipartFile file(String mime, byte[] bytes) {
        return new MockMultipartFile("photo", "../../test", mime, bytes);
    }

    @Test
    void optionalPhotoAndRealFormats() throws Exception {
        assertThat(service.validate(null)).isNull();
        for (String format : new String[] {"png", "jpeg"}) {
            var bytes = image(format, 10, 10);
            assertThat(service.validate(file("image/" + format, bytes)).bytes()).isEqualTo(bytes);
        }
    }

    @Test
    void rejectsEmptyCorruptUnsupportedAndMismatchedImages() throws Exception {
        assertThatThrownBy(() -> service.validate(file("image/png", new byte[0])))
                .isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> service.validate(file("image/png", new byte[] {1, 2, 3})))
                .isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> service.validate(file("image/jpeg", image("png", 2, 2))))
                .isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> service.validate(file("text/html", new byte[] {1})))
                .isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> service.validate(file("image/png", image("gif", 2, 2))))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void enforcesBytesAndDimensionBoundaries() throws Exception {
        var padded = Arrays.copyOf(image("png", 1, 1), PhotoService.MAX_BYTES);
        assertThat(service.validate(file("image/png", padded)).bytes())
                .hasSize(PhotoService.MAX_BYTES);
        assertThatThrownBy(
                        () ->
                                service.validate(
                                        file("image/png", new byte[PhotoService.MAX_BYTES + 1])))
                .isInstanceOfSatisfying(
                        ApiException.class, e -> assertThat(e.code).isEqualTo("PHOTO_TOO_LARGE"));
        assertThat(service.validate(file("image/png", image("png", 4096, 1)))).isNotNull();
        assertThatThrownBy(() -> service.validate(file("image/png", image("png", 4097, 1))))
                .isInstanceOf(ApiException.class);
        assertThat(service.validate(file("image/png", image("png", 4000, 3000)))).isNotNull();
        assertThatThrownBy(() -> service.validate(file("image/png", image("png", 4000, 3001))))
                .isInstanceOf(ApiException.class);
    }
}
