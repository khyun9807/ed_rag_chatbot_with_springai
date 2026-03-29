package spring_ai.tutorial.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Getter
@Setter
@ToString
public class QueryResponse {
    private String query;
    private String answer;
    private List<DocumentResponse> relevantDocs;

    public static QueryResponse create(
            String query,
            String answer,
            List<DocumentResponse> relevantDocs
    ){
        QueryResponse queryResponse = new QueryResponse();
        queryResponse.query = query;
        queryResponse.answer = answer;
        queryResponse.relevantDocs = relevantDocs;
        return queryResponse;
    }
}
