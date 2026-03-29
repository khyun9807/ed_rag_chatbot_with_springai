package spring_ai.tutorial.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentUploadResult {
    private String documentId;
    private String message;

    public static DocumentUploadResult create(
            String documentId,
            String message
    ){
        DocumentUploadResult documentUploadResult = new DocumentUploadResult();
        documentUploadResult.setDocumentId(documentId);
        documentUploadResult.setMessage(message);
        return documentUploadResult;
    }
}
