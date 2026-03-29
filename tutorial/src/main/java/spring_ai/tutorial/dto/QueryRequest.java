package spring_ai.tutorial.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

@Getter
@Setter
public class QueryRequest {
    @NotBlank
    private String query;
    private Integer maxResults = 3;
    private String model="gpt-5.4-nano";
}
