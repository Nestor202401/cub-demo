package com.cub.application.service;

import com.cub.application.dto.CoindeskRawResponseDto;
import com.cub.application.dto.TransformedCoindeskResponseDto;
import com.cub.application.entity.Currency;
import com.cub.application.repository.CurrencyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CoindeskServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private CurrencyRepository currencyRepository;

    private CoindeskService coindeskService;

    @BeforeEach
    void setUp() {
        coindeskService = new CoindeskService(restTemplate, currencyRepository);
    }

    @Test
    void testFormatTime() {
        String isoTime = "1990-01-01T00:00:00+00:00";
        String formatted = coindeskService.formatTime(isoTime, "Sep 2, 2024");
        assertEquals("1990/01/01 00:00:00", formatted);
    }

    @Test
    void testTransformCoindeskData() {
        // Arrange
        CoindeskRawResponseDto rawDto = new CoindeskRawResponseDto();
        CoindeskRawResponseDto.TimeInfo timeInfo = new CoindeskRawResponseDto.TimeInfo(
                "Sep 2, 2024 07:07:20 UTC",
                "2024-09-02T07:07:20+00:00",
                "Sep 2, 2024 at 08:07 BST"
        );
        rawDto.setTime(timeInfo);

        Map<String, CoindeskRawResponseDto.BpiDetail> bpi = new HashMap<>();
        bpi.put("USD", new CoindeskRawResponseDto.BpiDetail("USD", "&#36;", "57,756.298", "United States Dollar", new BigDecimal("57756.2984")));
        rawDto.setBpi(bpi);

        when(currencyRepository.findById("USD")).thenReturn(Optional.of(new Currency("USD", "美元")));

        // Act
        TransformedCoindeskResponseDto result = coindeskService.transformCoindeskData(rawDto);

        // Assert & Print
        System.out.println("=== 單元測試 - 資料轉換結果 ===");
        System.out.println("更新時間: " + result.getUpdateTime());
        System.out.println("幣別清單: " + result.getCurrencies());

        assertEquals("2024/09/02 07:07:20", result.getUpdateTime());
        assertEquals(1, result.getCurrencies().size());
        assertEquals("USD", result.getCurrencies().get(0).getCode());
        assertEquals("美元", result.getCurrencies().get(0).getName());
        assertEquals("57,756.298", result.getCurrencies().get(0).getRate());
    }

    @Test
    void testCreateMockCoindeskData() {
        CoindeskRawResponseDto mockData = coindeskService.createMockCoindeskData();
        assertNotNull(mockData);
        assertNotNull(mockData.getTime());
        assertEquals("Bitcoin", mockData.getChartName());
        assertEquals(3, mockData.getBpi().size());
        assertTrue(mockData.getBpi().containsKey("USD"));
        assertTrue(mockData.getBpi().containsKey("GBP"));
        assertTrue(mockData.getBpi().containsKey("EUR"));
    }
}
