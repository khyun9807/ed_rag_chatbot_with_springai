package spring_ai.tutorial.facade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import spring_ai.tutorial.dto.DocumentSearchResult;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.nio.CharBuffer;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
@Slf4j
public class InMemDocVectorStoreFacade {
    private final DocumentProcessingFacade documentProcessingFacade;

    private final VectorStore vectorStore;

    public void addFile(
            String id,
            File file,
            Map<String, Object> metaData
    ){
        log.debug("id, Adding file " + id + file.getAbsolutePath());
        try {
            String document;
            if (FilenameUtils.getExtension(file.getName()).toLowerCase().equals("pdf")) {
                document=documentProcessingFacade.extractTextFromPdf(file);
            } else {
                StringBuilder content = new StringBuilder();

                try (FileReader fileReader = new FileReader(file);
                     BufferedReader bufferedReader = new BufferedReader(fileReader)) {

                    String line;
                    while ((line = bufferedReader.readLine()) != null) {
                        content.append(line).append(System.lineSeparator());
                    }
                }

                document = content.toString();
            }

            addDocument(id,document,metaData);
        }
        catch (Exception e) {
            log.error("Error adding file " + id + file.getAbsolutePath(), e);
            throw new RuntimeException("Error adding file " + id + file.getAbsolutePath(), e);
        }
    }

    public void addDocument(
            String id,
            String document,
            Map<String, Object> metaData
    ){
        log.debug("id, Adding document " + id + document.length());

        try{
            metaData.put("id",id);
            Document documentObj = Document.builder()
                    .text(document)
                    .metadata(metaData)
                    .build();

            TokenTextSplitter textSplitter = TokenTextSplitter.builder()
                    .withChunkSize(512)           // 원하는 청크 크기
                    .withMinChunkSizeChars(350)   // 최소 청크 크기
                    .withMinChunkLengthToEmbed(5) // 임베딩할 최소 청크 길이
                    .withMaxNumChunks(10000)      // 최대 청크 수
                    .withKeepSeparator(true)      // 구분자 유지 여부
                    .build();

            List<Document> chunks = textSplitter.split(documentObj);

            vectorStore.add(chunks);

            log.info("Added document " + id + document.length());
        }
        catch(Exception e){
            log.error("Error adding document " + id + document.length(), e);
            throw new RuntimeException("Error adding document " + id + document.length(), e);
        }
    }

    public List<DocumentSearchResult> similaritySearch(
            String query, Integer maxResults
    ){
        log.debug("query = " + query + ", maxResults = " + maxResults);

        try{
            SearchRequest searchRequest = SearchRequest.builder()
                    .query(query)
                    .topK(maxResults)
                    .build();

            List<Document> documents = vectorStore.similaritySearch(searchRequest);

            List<DocumentSearchResult> result = documents.stream().map(document -> {
                DocumentSearchResult documentSearchResult = new DocumentSearchResult();
                documentSearchResult.setId(document.getMetadata().get("id").toString());
                documentSearchResult.setContent(document.getText());
                documentSearchResult.setScore(document.getScore());
                documentSearchResult.setMetadata(document.getMetadata());
                return documentSearchResult;
            }).toList();

            return result;
        }
        catch (Exception e){
            log.error("Error similaritySearch", e);

            throw new RuntimeException("Error similaritySearch", e);
        }
    }
}
