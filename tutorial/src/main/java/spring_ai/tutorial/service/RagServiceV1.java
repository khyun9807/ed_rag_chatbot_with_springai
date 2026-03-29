package spring_ai.tutorial.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;
import spring_ai.tutorial.dto.DocumentSearchResult;
import spring_ai.tutorial.facade.InMemDocVectorStoreFacade;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RagServiceV1 {
    private final InMemDocVectorStoreFacade vectorStoreFacade;
    private final ChatServiceV1 chatService;


    public String uploadPdfFile(File file, String originalFilename) {
        String documentId = UUID.randomUUID().toString();
        log.info("Uploading file " + originalFilename + " to " + file.getAbsolutePath());

        Map<String,Object> docMetaData=new HashMap<>();
        docMetaData.put("originalFilename", originalFilename);
        docMetaData.put("uploadtime", System.currentTimeMillis());

        try{
            vectorStoreFacade.addFile(documentId,file,docMetaData);
            log.info("File uploaded successfully");
            return documentId;
        }
        catch (Exception e){
            log.error("Error uploading file {} to {}", originalFilename, file.getAbsolutePath());
            throw new RuntimeException("Error uploading file " + originalFilename + " to " + file.getAbsolutePath());
        }
    }

    public List<DocumentSearchResult> retrieveRelevantDocuments(
            String question, Integer maxResults
    ){
        log.debug("Retrieving {} results from RAG with {}", maxResults, question);

        return vectorStoreFacade.similaritySearch(question,maxResults);
    }

    public String generateAnswerWithContexts(
            String question, List<DocumentSearchResult> relevantDocuments
    ){
        log.debug("Generating answer with contexts");

        if(relevantDocuments.isEmpty()){
            log.info("No documents found");
            return "관련 정보를 찾을 수 없습니다. 다른 질문을 시도하거나 관련 문서를 업로드해 주세요.";
        }

        int index=1;
        StringBuilder sb=new StringBuilder();
        for(DocumentSearchResult document:relevantDocuments){
            sb.append(index).append(":").append(document.getContent()).append("\n");
        }

        String context=sb.toString();
        String systemPromptText=("""
            당신은 지식 기반 Q&A 시스템입니다. 
            사용자의 질문에 대한 답변을 다음 정보를 바탕으로 생성해주세요.
            주어진 정보에 답이 없다면 모른다고 솔직히 말해주세요.
            답변 마지막에 사용한 정보의 출처 번호 [1], [2] 등을 반드시 포함해주세요.
            
            정보:
        """+context).trim();

        try{
            ChatResponse chatResponse = chatService.openAiChat(question, systemPromptText);
            log.debug("Chat response: {}", chatResponse);
            String text = chatResponse.getResult().getOutput().getText();
            return text+context;
        } catch (Exception e) {
            log.error("Error generating answer with contexts {}", context);
            return "AI 모델 호출 중 오류가 발생했습니다. 검색 결과만 제공합니다:\n\n" +context;
        }
    }
}
