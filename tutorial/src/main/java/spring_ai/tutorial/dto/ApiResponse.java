package spring_ai.tutorial.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@Builder
public class ApiResponse {
    private Boolean success;

    private Map<String,String> data;

    private String error;

    public static ApiResponse create(
            Boolean success,
            Map<String,String> data,
            String error
    ){
        return ApiResponse.builder()
                .success(success)
                .data(data)
                .error(error)
                .build();
    }
}
