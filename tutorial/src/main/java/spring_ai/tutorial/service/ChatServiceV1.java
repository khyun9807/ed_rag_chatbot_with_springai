package spring_ai.tutorial.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatServiceV1 {

    private final OpenAiApi openAiApi;

    //private final String MODEL = "gpt-3.5-turbo";
    private final String MODEL = "gpt-5.4-nano";

    public ChatResponse openAiChat(
            String userInput,
            String systemMessage
    ) {
        try{
            SystemMessage systemMessageObj = SystemMessage.builder().text(systemMessage).build();
            UserMessage userMessageObj = UserMessage.builder().text(userInput).build();
            List<Message> messages = List.of(systemMessageObj, userMessageObj);

            ChatOptions chatOptions = ChatOptions.builder()
                    .model(MODEL)
                    //.temperature()
                    //.stopSequences()
                    .build();

            Prompt prompt = Prompt.builder()
                    .messages(messages)
                    .chatOptions(chatOptions)
                    .build();

            OpenAiChatModel chatModel = OpenAiChatModel.builder()
                    .openAiApi(openAiApi)
                    .build();

            return chatModel.call(prompt);
        }
        catch (Exception e){
            log.error("Error in openAiChat",e);
            return null;
        }
    }
}
