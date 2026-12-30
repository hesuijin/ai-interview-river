package interview.river.modules.resume.service;

import interview.river.common.config.AppConfigProperties;
import interview.river.common.exception.BusinessException;
import interview.river.common.exception.ErrorCode;
import interview.river.common.model.AsyncTaskStatus;
import interview.river.infrastructure.file.FileHashService;
import interview.river.infrastructure.file.FileStorageService;
import interview.river.infrastructure.file.FileValidationService;
import interview.river.modules.resume.model.ResumeEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @author River
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeUploadService {

    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;

    private final ResumeParseService parseService;
    private final FileStorageService storageService;
    private final ResumePersistenceService persistenceService;
    private final AppConfigProperties appConfig;
    private final FileValidationService fileValidationService;
    private final FileHashService fileHashService;

    public Map<String, Object> upload(MultipartFile file) {
        fileValidationService.validateFile(file, MAX_FILE_SIZE, "简历");

        String contentType = parseService.detectContentType(file);
        fileValidationService.validateContentTypeByList(
                contentType,
                appConfig.getAllowedTypes(),
                "不支持的文件类型: " + contentType
        );

        String fileHash = fileHashService.calculateHash(file);
        Optional<ResumeEntity> existing = persistenceService.findExistingResume(fileHash);
        if (existing.isPresent()) {
            return duplicateResponse(persistenceService.touchExistingResume(existing.get()));
        }

        String resumeText = parseService.parseResume(file);
        if (resumeText == null || resumeText.isBlank()) {
            throw new BusinessException(ErrorCode.RESUME_PARSE_FAILED, "无法从文件中提取文本内容，请确保文件不是扫描版PDF");
        }

        String fileKey = storageService.uploadResume(file);
        String fileUrl = storageService.getFileUrl(fileKey);
        ResumeEntity saved;
        try {
            saved = persistenceService.saveResume(file, fileHash, resumeText, fileKey, fileUrl);
        } catch (RuntimeException saveError) {
            deleteStoredFileAfterFailure(fileKey);
            throw saveError;
        }

        return successResponse(saved);
    }

    private Map<String, Object> successResponse(ResumeEntity resume) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("resume", resumeInfo(resume));
        result.put("storage", storageInfo(resume));
        result.put("duplicate", false);
        result.put("message", "");
        return result;
    }

    private Map<String, Object> duplicateResponse(ResumeEntity resume) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("resume", resumeInfo(resume));
        result.put("storage", storageInfo(resume));
        result.put("duplicate", true);
        result.put("message", "检测到相同简历，已返回现有简历");
        return result;
    }

    private Map<String, Object> resumeInfo(ResumeEntity resume) {
        Map<String, Object> resumeInfo = new LinkedHashMap<>();
        resumeInfo.put("id", resume.getId());
        resumeInfo.put("filename", resume.getOriginalFilename());
        AsyncTaskStatus status = resume.getAnalyzeStatus();
        resumeInfo.put("analyzeStatus", status == null ? AsyncTaskStatus.PENDING.name() : status.name());
        return resumeInfo;
    }

    private Map<String, Object> storageInfo(ResumeEntity resume) {
        Map<String, Object> storageInfo = new LinkedHashMap<>();
        storageInfo.put("fileKey", resume.getStorageKey() == null ? "" : resume.getStorageKey());
        storageInfo.put("fileUrl", resume.getStorageUrl() == null ? "" : resume.getStorageUrl());
        storageInfo.put("resumeId", resume.getId());
        return storageInfo;
    }

    private void deleteStoredFileAfterFailure(String fileKey) {
        try {
            storageService.deleteResume(fileKey);
        } catch (RuntimeException cleanupError) {
            log.warn("数据库保存失败，清理存储对象失败: fileKey={}", fileKey);
        }
    }
}
