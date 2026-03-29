package spring_ai.tutorial.config;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import spring_ai.tutorial.facade.EmbeddingFacade;

@Configuration
@RequiredArgsConstructor
public class VectorStoreConfig {
    private final EmbeddingFacade embeddingFacade;

    @Bean
    public VectorStore vectorStore() {
        return SimpleVectorStore
                .builder(embeddingFacade.getOpenAiEmbeddingModel())
                .build();
    }
}
