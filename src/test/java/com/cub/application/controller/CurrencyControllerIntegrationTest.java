package com.cub.application.controller;

import com.cub.application.entity.Currency;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CurrencyControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @Order(1)
    void testQueryCurrencies() throws Exception {
        System.out.println("\n=== 整合測試 1: 查詢幣別對應表資料 (GET) ===");
        MvcResult result = mockMvc.perform(get("/api/currency"))
                .andExpect(status().isOk())
                .andReturn();

        String responseJson = result.getResponse().getContentAsString();
        System.out.println("查詢結果:\n" + responseJson);
    }

    @Test
    @Order(2)
    void testCreateCurrency() throws Exception {
        System.out.println("\n=== 整合測試 2: 新增幣別對應表資料 (POST) ===");
        Currency jpy = new Currency("JPY", "日圓");

        MvcResult result = mockMvc.perform(post("/api/currency")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jpy)))
                .andExpect(status().isCreated())
                .andReturn();

        String responseJson = result.getResponse().getContentAsString();
        System.out.println("新增結果 (201 Created):\n" + responseJson);
    }

    @Test
    @Order(3)
    void testCreateCurrencyAlreadyExists() throws Exception {
        System.out.println("\n=== 整合測試 3: 重複新增已存在的幣別應回傳 400 ===");
        Currency usd = new Currency("USD", "重複美元");

        mockMvc.perform(post("/api/currency")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(usd)))
                .andExpect(status().isBadRequest());

        System.out.println("重複新增 USD 正確返回 400 Bad Request (已存在，不允許覆蓋)。");
    }

    @Test
    @Order(4)
    void testUpdateCurrency() throws Exception {
        System.out.println("\n=== 整合測試 4: 修改幣別對應表資料 (PUT) ===");
        Currency updatedJpy = new Currency("JPY", "日幣");

        MvcResult result = mockMvc.perform(put("/api/currency/JPY")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedJpy)))
                .andExpect(status().isOk())
                .andReturn();

        String responseJson = result.getResponse().getContentAsString();
        System.out.println("修改結果:\n" + responseJson);
    }

    @Test
    @Order(5)
    void testUpdateCurrencyNotFound() throws Exception {
        System.out.println("\n=== 整合測試 5: 修改不存在的幣別應回傳 404 ===");
        Currency nonExistent = new Currency("XXX", "未知幣");

        mockMvc.perform(put("/api/currency/XXX")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nonExistent)))
                .andExpect(status().isNotFound());

        System.out.println("修改不存在幣別 XXX 正確回傳 404 Not Found。");
    }

    @Test
    @Order(6)
    void testDeleteCurrency() throws Exception {
        System.out.println("\n=== 整合測試 6: 刪除幣別對應表資料 (DELETE) ===");
        mockMvc.perform(delete("/api/currency/JPY"))
                .andExpect(status().isNoContent());

        System.out.println("成功刪除 JPY 幣別。再次查詢所有幣別：");
        MvcResult result = mockMvc.perform(get("/api/currency"))
                .andExpect(status().isOk())
                .andReturn();
        System.out.println("當前幣別清單:\n" + result.getResponse().getContentAsString());
    }
}
