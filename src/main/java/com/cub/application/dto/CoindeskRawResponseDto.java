package com.cub.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CoindeskRawResponseDto {

    private TimeInfo time;
    private String disclaimer;
    private String chartName;
    private Map<String, BpiDetail> bpi;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeInfo {
        private String updated;
        @JsonProperty("updatedISO")
        private String updatedISO;
        private String updateduk;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BpiDetail {
        private String code;
        private String symbol;
        private String rate;
        private String description;
        @JsonProperty("rate_float")
        private BigDecimal rateFloat;
    }
}
