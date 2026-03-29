package spring_ai.tutorial.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.Response;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import spring_ai.tutorial.dto.ApiResponse;
import spring_ai.tutorial.dto.ChatRequest;
import spring_ai.tutorial.service.ChatServiceV1;

import javax.xml.validation.Schema;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/chat")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "Chat API", description = "OpenAI API를 통한 채팅 기능")
public class ChatControllerV1 {
    private final ChatServiceV1 chatService;

    @PostMapping("/query")
    @Operation(
            summary = "LLM 채팅 메시지 전송",
            description = "사용자의 메시지를 받아 OpenAI API를 통해 응답을 생성합니다."
    )
    ResponseEntity<ApiResponse> sendMessage(
            ChatRequest chatRequest
    ) {
        try {
            String systemMessage = "You are a helpful AI assistant.";

            ChatResponse chatResponse = chatService.openAiChat(
                    chatRequest.getQuery(),
                    systemMessage
            );

            log.info("chatResponse: {}", chatResponse);

            Map<String, String> answer = Map.of(
                    "answer",
                    chatResponse.getResult().getOutput().getText()
            );

            return ResponseEntity.ok(
                    ApiResponse.create(
                            true,
                            answer,
                            null
                    )
            );
        } catch (Exception e) {
            log.error("Error");
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(
                            ApiResponse.create(
                                    false,
                                    null,
                                    "Error during"
                            )
                    );
        }
    }
}
