package interview.river.modules.resume.service;

import interview.river.common.exception.BusinessException;
import interview.river.common.exception.ErrorCode;
import interview.river.common.log.ErrorLogSanitizer;
import interview.river.common.model.AsyncTaskStatus;
import interview.river.modules.resume.model.ResumeEntity;
import interview.river.modules.resume.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

/**
 * @author River
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResumePersistenceService {

    private final ResumeRepository resumeRepository;

    public Optional<ResumeEntity> findExistingResume(String fileHash) {
        return resumeRepository.findByFileHash(fileHash);
    }

    @Transactional
    public ResumeEntity touchExistingResume(ResumeEntity resume) {
        resume.incrementAccessCount();
        return resumeRepository.save(resume);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResumeEntity saveResume(
            MultipartFile file,
            String fileHash,
            String resumeText,
            String storageKey,
            String storageUrl
    ) {
        ResumeEntity resume = new ResumeEntity();
        resume.setFileHash(fileHash);
        resume.setOriginalFilename(file.getOriginalFilename() == null ? "resume" : file.getOriginalFilename());
        resume.setFileSize(file.getSize());
        resume.setContentType(file.getContentType());
        resume.setStorageKey(storageKey);
        resume.setStorageUrl(storageUrl);
        resume.setResumeText(resumeText);
        resume.setAnalyzeStatus(AsyncTaskStatus.PENDING);

        try {
            return resumeRepository.save(resume);
        } catch (Exception e) {
            log.error("保存简历失败: {}", ErrorLogSanitizer.summarize(e), ErrorLogSanitizer.forLogging(e));
            throw new BusinessException(ErrorCode.RESUME_UPLOAD_FAILED, "保存简历失败");
        }
    }
}
