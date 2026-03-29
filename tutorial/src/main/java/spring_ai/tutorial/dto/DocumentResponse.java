package spring_ai.tutorial.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
public class DocumentResponse {
    private String id;
    private String content;
    private Map<String,Object> metadata;
    private Double score;
}
