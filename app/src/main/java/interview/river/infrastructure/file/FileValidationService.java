package interview.river.infrastructure.file;

import interview.river.common.exception.BusinessException;
import interview.river.common.exception.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author River
 */
@Service
public class FileValidationService {

    public void validateFile(MultipartFile file, long maxSizeBytes, String fileTypeName) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "请选择要上传的" + fileTypeName + "文件");
        }
        if (file.getSize() > maxSizeBytes) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "文件大小超过限制");
        }
    }

    public void validateContentTypeByList(String contentType, List<String> allowedTypes, String errorMessage) {
        if (contentType == null || allowedTypes == null || allowedTypes.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, errorMessage);
        }
        String lowerContentType = contentType.toLowerCase();
        boolean allowed = allowedTypes.stream().anyMatch(type -> {
            String lowerAllowed = type.toLowerCase();
            return lowerContentType.contains(lowerAllowed) || lowerAllowed.contains(lowerContentType);
        });
        if (!allowed) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, errorMessage);
        }
    }
}
