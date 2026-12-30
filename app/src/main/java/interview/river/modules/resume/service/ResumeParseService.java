package interview.river.modules.resume.service;

import interview.river.infrastructure.file.ContentTypeDetectionService;
import interview.river.infrastructure.file.DocumentParseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author River
 */
@Service
@RequiredArgsConstructor
public class ResumeParseService {

    private final DocumentParseService documentParseService;
    private final ContentTypeDetectionService contentTypeDetectionService;

    public String detectContentType(MultipartFile file) {
        return contentTypeDetectionService.detectContentType(file);
    }

    public String parseResume(MultipartFile file) {
        return documentParseService.parseContent(file);
    }


}
