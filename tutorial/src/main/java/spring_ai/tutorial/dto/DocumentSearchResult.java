package spring_ai.tutorial.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class DocumentSearchResult {
    private String id;
    private String content;
    private Map<String,Object> metadata;
    private Double score;

    public DocumentResponse toDocumentResponse() {
        DocumentResponse documentResponse = new DocumentResponse();
        documentResponse.setScore(score);
        documentResponse.setMetadata(metadata);
        documentResponse.setId(id);

        String temp;
        if(content.length()>500){
            temp = content.substring(0, 499) + "...";
        }
        else{
            temp = content;
        }

        documentResponse.setContent(temp);
        return documentResponse;
    }
}
