package interview.river.common.ai;

import interview.river.common.result.Result;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * @author River
 */
@ExtendWith(MockitoExtension.class)
class AiChatControllerTest {

    @Mock
    private AiChatService aiChatService;

    @InjectMocks
    private AiChatController controller;

    @Test
    void shouldReturnModelContentInResult() {
        when(aiChatService.chat("ping")).thenReturn("pong");

        Result<String> result = controller.chat(new AiChatController.ChatRequest("ping"));

        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).isEqualTo("pong");
    }
}
