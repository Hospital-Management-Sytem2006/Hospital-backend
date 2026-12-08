package com.hospital.hospital_management.service;

import com.hospital.hospital_management.dto.response.SearchResultResponse;

public interface SearchService {
    SearchResultResponse search(String keyword);
}