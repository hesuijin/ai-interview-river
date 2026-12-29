package interview.river.common.exception;

import interview.river.common.result.Result;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author River
 */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldConvertBusinessException() {
        Result<Void> result = handler.handleBusinessException(
                new BusinessException(ErrorCode.INTERVIEW_SESSION_NOT_FOUND)
        );

        assertThat(result.getCode()).isEqualTo(3001);
        assertThat(result.getMessage()).isEqualTo("面试会话不存在");
        assertThat(result.isSuccess()).isFalse();
    }

    @Test
    void shouldConvertIllegalArgumentException() {
        Result<Void> result = handler.handleIllegalArgumentException(
                new IllegalArgumentException("bad request")
        );

        assertThat(result.getCode()).isEqualTo(400);
        assertThat(result.getMessage()).isEqualTo("bad request");
    }

    @Test
    void shouldHideUnknownExceptionDetails() {
        Result<Void> result = handler.handleException(
                new IllegalStateException("sensitive detail")
        );

        assertThat(result.getCode()).isEqualTo(500);
        assertThat(result.getMessage()).isEqualTo("系统繁忙，请稍后重试");
        assertThat(result.getMessage()).doesNotContain("sensitive detail");
    }
}
