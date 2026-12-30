package interview.river.common.ai;

import interview.river.common.exception.BusinessException;
import interview.river.common.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author River
 */
class AiChatServiceTest {

    @Test
    void shouldReturnModelContent() {
        AtomicReference<Prompt> capturedPrompt = new AtomicReference<>();
        ChatModel model = new ChatModel() {

            @Override
            public ChatOptions getOptions() {
                return OpenAiChatOptions.builder().model("test-model").build();
            }

            @Override
            public ChatResponse call(Prompt prompt) {
                capturedPrompt.set(prompt);
                return new ChatResponse(List.of(new Generation(new AssistantMessage("pong"))));
            }
        };
        AiChatService service = new AiChatService(ChatClient.builder(model));

        String answer = service.chat("ping");

        assertThat(answer).isEqualTo("pong");
        assertThat(capturedPrompt.get().getContents()).contains("ping");
    }

    @Test
    void shouldRejectBlankMessageBeforeCallingModel() {
        ChatModel model = new ChatModel() {

            @Override
            public ChatOptions getOptions() {
                return OpenAiChatOptions.builder().model("test-model").build();
            }

            @Override
            public ChatResponse call(Prompt prompt) {
                throw new AssertionError("模型不应被调用");
            }
        };
        AiChatService service = new AiChatService(ChatClient.builder(model));

        assertThatThrownBy(() -> service.chat("   "))
                .isInstanceOf(BusinessException.class)
                .extracting(error -> ((BusinessException) error).getCode())
                .isEqualTo(ErrorCode.BAD_REQUEST.getCode());
    }
}
