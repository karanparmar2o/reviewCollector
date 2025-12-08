package com.ReviewCollector.reviewCollector.DTO;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SuggestionDTO {
    private Long id;
    private String content;
    private String sectorName;
    private String status;
    private String priority;
}

