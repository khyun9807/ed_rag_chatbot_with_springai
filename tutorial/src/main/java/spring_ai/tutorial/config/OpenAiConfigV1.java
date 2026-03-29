package spring_ai.tutorial.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.retry.RetryUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class OpenAiConfigV1 {
    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    @Value("${spring.ai.openai.embedding.options.model}")
    private String embeddingModelName;

    @Bean
    OpenAiApi openAiApi() {
        log.info("OpenAI API Client 초기화");

        return OpenAiApi.builder()
                .apiKey(apiKey)
                .build();
    }

    @Bean
    OpenAiEmbeddingModel openAiEmbeddingModel() {
        OpenAiEmbeddingOptions openAiEmbeddingOptions
                = OpenAiEmbeddingOptions.builder()
                .model(embeddingModelName)
                .build();
        return new OpenAiEmbeddingModel(
                openAiApi(),
                MetadataMode.EMBED,
                openAiEmbeddingOptions,
                RetryUtils.DEFAULT_RETRY_TEMPLATE
        );
    }
}
