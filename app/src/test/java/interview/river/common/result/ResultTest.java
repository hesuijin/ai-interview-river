package interview.river.common.result;

import interview.river.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author River
 */
class ResultTest {

    @Test
    void shouldWrapSuccessfulData() {
        Result<String> result = Result.success("river");

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getMessage()).isEqualTo("success");
        assertThat(result.getData()).isEqualTo("river");
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    void shouldWrapErrorCode() {
        Result<Void> result = Result.error(ErrorCode.RESUME_NOT_FOUND);

        assertThat(result.getCode()).isEqualTo(2001);
        assertThat(result.getMessage()).isEqualTo("简历不存在");
        assertThat(result.getData()).isNull();
        assertThat(result.isSuccess()).isFalse();
    }

    @Test
    void shouldWrapCustomError() {
        Result<Void> result = Result.error(400, "参数错误");

        assertThat(result.getCode()).isEqualTo(400);
        assertThat(result.getMessage()).isEqualTo("参数错误");
        assertThat(result.isSuccess()).isFalse();
    }
}
