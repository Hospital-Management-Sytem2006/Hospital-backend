package com.hospital.hospital_management.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SearchResultResponse {
    private List<SearchItem> patients;
    private List<SearchItem> doctors;
    private List<SearchItem> appointments;

    @Data
    @Builder
    public static class SearchItem {
        private Long id;
        private String title;      // e.g. patient full name
        private String subtitle;   // e.g. phone / department
        private String url;        // frontend link to navigate to
    }
}