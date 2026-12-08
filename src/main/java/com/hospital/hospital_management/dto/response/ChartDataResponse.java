package com.hospital.hospital_management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.io.Serializable;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class ChartDataResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<String> labels;
    private List<Number> data;
}