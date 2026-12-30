package interview.river.infrastructure.file;

import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

/**
 * @author River
 */
@Service
public class TextCleaningService {

    private static final Pattern IMAGE_FILENAME_LINE =
            Pattern.compile("(?m)^image\\d+\\.(png|jpe?g|gif|bmp|webp)\\s*$");
    private static final Pattern IMAGE_URL =
            Pattern.compile("https?://\\S+?\\.(png|jpe?g|gif|bmp|webp)(\\?\\S*)?", Pattern.CASE_INSENSITIVE);
    private static final Pattern FILE_URL =
            Pattern.compile("file:(//)?\\S+", Pattern.CASE_INSENSITIVE);
    private static final Pattern SEPARATOR_LINE =
            Pattern.compile("(?m)^\\s*[-_*=]{3,}\\s*$");
    private static final Pattern CONTROL_CHARS =
            Pattern.compile("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F]");

    public String cleanText(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }

        String cleaned = CONTROL_CHARS.matcher(text).replaceAll("");
        cleaned = IMAGE_FILENAME_LINE.matcher(cleaned).replaceAll("");
        cleaned = IMAGE_URL.matcher(cleaned).replaceAll("");
        cleaned = FILE_URL.matcher(cleaned).replaceAll("");
        cleaned = SEPARATOR_LINE.matcher(cleaned).replaceAll("");
        cleaned = cleaned.replace("\r\n", "\n").replace("\r", "\n");
        cleaned = cleaned.replaceAll("(?m)[ \t]+$", "");
        cleaned = cleaned.replaceAll("\\n{3,}", "\n\n");
        return cleaned.strip();
    }
}
