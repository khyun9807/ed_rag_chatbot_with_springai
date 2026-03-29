package spring_ai.tutorial.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChatRequest {
    @NotBlank
    private String query;

    //@NotBlank
    //private String model;
}
