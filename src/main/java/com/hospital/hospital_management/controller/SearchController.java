package com.hospital.hospital_management.controller;

import com.hospital.hospital_management.dto.response.SearchResultResponse;
import com.hospital.hospital_management.service.SearchService;
import com.hospital.hospital_management.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public ApiResponse<SearchResultResponse> search(@RequestParam String q) {
        return ApiResponse.success("Search results", searchService.search(q));
    }
}