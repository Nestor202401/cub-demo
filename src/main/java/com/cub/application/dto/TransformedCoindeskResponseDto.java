package com.cub.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransformedCoindeskResponseDto {

    private String updateTime;
    private List<CurrencyDetailDto> currencies;

}
