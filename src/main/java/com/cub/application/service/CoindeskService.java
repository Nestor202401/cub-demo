package com.cub.application.service;

import com.cub.application.dto.CoindeskRawResponseDto;
import com.cub.application.dto.CurrencyDetailDto;
import com.cub.application.dto.TransformedCoindeskResponseDto;
import com.cub.application.entity.Currency;
import com.cub.application.repository.CurrencyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class CoindeskService {

    @Value("${coindesk.api.url}")
    private String coindeskUrl;

    @Value("${coindesk.api.mock-enabled:false}")
    private boolean mockEnabled;

    private final RestTemplate restTemplate;
    private final CurrencyRepository currencyRepository;


    @Autowired
    public CoindeskService(RestTemplate restTemplate, CurrencyRepository currencyRepository) {
        this.restTemplate = restTemplate;
        this.currencyRepository = currencyRepository;
    }

    public CoindeskRawResponseDto fetchRawCoindeskData() {
        if (mockEnabled) {
            return createMockCoindeskData();
        }
        return restTemplate.getForObject(coindeskUrl, CoindeskRawResponseDto.class);
    }

    public CoindeskRawResponseDto createMockCoindeskData() {
        CoindeskRawResponseDto mockDto = new CoindeskRawResponseDto();
        CoindeskRawResponseDto.TimeInfo timeInfo = new CoindeskRawResponseDto.TimeInfo(
                "Sep 2, 2024 07:07:20 UTC",
                "2024-09-02T07:07:20+00:00",
                "Sep 2, 2024 at 08:07 BST"
        );
        mockDto.setTime(timeInfo);
        mockDto.setDisclaimer("Mock data generated for offline testing");
        mockDto.setChartName("Bitcoin");

        java.util.Map<String, CoindeskRawResponseDto.BpiDetail> bpi = new java.util.HashMap<>();
        bpi.put("USD", new CoindeskRawResponseDto.BpiDetail("USD", "&#36;", "57,756.298", "United States Dollar", new java.math.BigDecimal("57756.2984")));
        bpi.put("GBP", new CoindeskRawResponseDto.BpiDetail("GBP", "&pound;", "43,984.02", "British Pound Sterling", new java.math.BigDecimal("43984.0203")));
        bpi.put("EUR", new CoindeskRawResponseDto.BpiDetail("EUR", "&euro;", "52,243.287", "Euro", new java.math.BigDecimal("52243.2865")));

        mockDto.setBpi(bpi);
        return mockDto;
    }

    public TransformedCoindeskResponseDto getTransformedData() {
        CoindeskRawResponseDto rawDto = fetchRawCoindeskData();
        return transformCoindeskData(rawDto);
    }

    public TransformedCoindeskResponseDto transformCoindeskData(CoindeskRawResponseDto rawDto) {
        if (rawDto == null) {
            return TransformedCoindeskResponseDto.builder()
                    .updateTime("")
                    .currencies(new ArrayList<>())
                    .build();
        }

        String formattedTime = "";
        if (rawDto.getTime() != null) {
            formattedTime = formatTime(rawDto.getTime().getUpdatedISO(), rawDto.getTime().getUpdated());
        }

        List<CurrencyDetailDto> currencyDetails = new ArrayList<>();
        if (rawDto.getBpi() != null) {
            for (CoindeskRawResponseDto.BpiDetail bpi : rawDto.getBpi().values()) {
                String code = bpi.getCode();
                String chineseName = currencyRepository.findById(code)
                        .map(Currency::getName)
                        .orElse("未知幣別");

                currencyDetails.add(CurrencyDetailDto.builder()
                        .code(code)
                        .name(chineseName)
                        .rate(bpi.getRate())
                        .build());
            }
        }

        return TransformedCoindeskResponseDto.builder()
                .updateTime(formattedTime)
                .currencies(currencyDetails)
                .build();
    }

    public String formatTime(String updatedIso, String defaultUpdated) {
        if (updatedIso != null && !updatedIso.trim().isEmpty()) {
            try {
                OffsetDateTime odt = OffsetDateTime.parse(updatedIso);
                return odt.format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"));
            } catch (Exception e) {
                // Ignore and fallback
            }
        }
        return defaultUpdated != null ? defaultUpdated : "";
    }
}
