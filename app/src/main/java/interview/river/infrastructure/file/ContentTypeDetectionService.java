package interview.river.infrastructure.file;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * @author River
 */
@Service
public class ContentTypeDetectionService {

    private final Tika tika = new Tika();

    public String detectContentType(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            return tika.detect(inputStream, file.getOriginalFilename());
        } catch (IOException e) {
            return file.getContentType();
        }
    }
}
