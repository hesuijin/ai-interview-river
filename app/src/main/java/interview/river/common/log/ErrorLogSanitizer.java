package interview.river.common.log;

/**
 * @author River
 */
public final class ErrorLogSanitizer {

    private ErrorLogSanitizer() {
    }

    public static String summarize(Throwable e) {
        if (e == null) {
            return "unknown";
        }
        return e.getClass().getSimpleName();
    }

    public static String summarize(String message) {
        if (message == null || message.isBlank()) {
            return "";
        }
        return "external-error";
    }

    public static Throwable forLogging(Throwable error) {
        String errorType = error == null ? "unknown" : error.getClass().getSimpleName();
        SanitizedLogException sanitized = new SanitizedLogException(errorType);
        if (error != null) {
            sanitized.setStackTrace(error.getStackTrace());
        }
        return sanitized;
    }

    private static final class SanitizedLogException extends Exception {

        private SanitizedLogException(String errorType) {
            super("sanitized-error type=" + errorType, null, false, true);
        }
    }
}
