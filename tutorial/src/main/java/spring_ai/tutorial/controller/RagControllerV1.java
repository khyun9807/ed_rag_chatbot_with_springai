package spring_ai.tutorial.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import spring_ai.tutorial.dto.*;
import spring_ai.tutorial.service.RagServiceV1;

import java.io.File;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/rag")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "RAG API", description = "Retrieval-Augmented Generation 기능을 위한 API")
public class RagControllerV1 {
    private final RagServiceV1 ragService;

    @Operation(
            summary = "PDF 문서 업로드",
            description = "PDF 파일을 업로드하여 벡터 스토어에 저장합니다. 추후 질의에 활용됩니다."
    )
    @PostMapping(value = "/documents",consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse> uploadDocument(
            @RequestParam("file") MultipartFile file){
        log.info("uplaodDocument called {}", file.getOriginalFilename());

        if(file.isEmpty()){
            log.warn("uplaodDocument called with empty file");
            return ResponseEntity.badRequest().body(
                    ApiResponse.create(false,null,"empty file")
            );
        }

        String extension = FilenameUtils.getExtension(file.getOriginalFilename());
        if(!extension.toLowerCase().equals("pdf")){
            log.warn("uplaodDocument called with unsupported extension {}", extension);
            return ResponseEntity.badRequest().body(
                    ApiResponse.create(false,null,"unsupported extension")
            );
        }

        File tempFile;
        try{
            tempFile=File.createTempFile("upload_",".pdf");
            if(tempFile.exists()){
                log.debug("temp file generated");
                file.transferTo(tempFile);
            }
        }
        catch(Exception e){
            log.error("upload temp file generation failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    ApiResponse.create(false,null,"upload temp file generation failed")
            );
        }

        try{
            String documentId = ragService.uploadPdfFile(tempFile, file.getOriginalFilename());

            log.info("uplaodDocument called with id {}", documentId);

            return ResponseEntity.ok(
                    ApiResponse.create(true,
                            Map.of("data",DocumentUploadResult.create(documentId,"sucess to upload").toString())
                            ,null)
            );
        }
        catch(Exception e){
            log.error("upload temp file generation failed");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    ApiResponse.create(false,null,"upload temp file generation failed")
            );
        }
        finally{
            if(tempFile.exists()){
                tempFile.delete();
                log.debug("temp file deleted");
            }
        }
    }

    @Operation(
            summary = "RAG 질의 수행",
            description = "사용자 질문에 대해 관련 문서를 검색하고 RAG 기반 응답을 생성합니다."
    )
    @PostMapping("/query")
    public ResponseEntity<ApiResponse> queryWithRag(
            @RequestBody QueryRequest queryRequest
    ){
        log.info("queryWithRag called");

        try{
            List<DocumentSearchResult> documentSearchResults = ragService.retrieveRelevantDocuments(
                    queryRequest.getQuery(),
                    queryRequest.getMaxResults()
            );
            String answer = ragService.generateAnswerWithContexts(
                    queryRequest.getQuery(),
                    documentSearchResults
            );

            return ResponseEntity.ok(
                    ApiResponse.create(
                            true,
                            Map.of("data",
                                    QueryResponse.create(
                                            queryRequest.getQuery(),
                                            answer,
                                            documentSearchResults.stream().map(DocumentSearchResult::toDocumentResponse).toList()
                                    ).toString()),
                            null
                    )
            );
        }
        catch(Exception e){
            log.error("queryWithRag failed with exception");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                    ApiResponse.create(false,null,"queryWithRag failed with exception")
            );
        }
    }
}
