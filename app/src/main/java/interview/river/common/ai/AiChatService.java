package interview.river.common.ai;

import interview.river.common.exception.BusinessException;
import interview.river.common.exception.ErrorCode;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * @author River
 */
@Service
public class AiChatService {

    private final ChatClient chatClient;

    public AiChatService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String chat(String message) {
        if (message == null || message.isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "用户消息不能为空");
        }
        String responseString = chatClient.prompt()
                .user(message)
                .call()
                .content();

        return responseString;
    }
}
