package com.cub.application.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class CoindeskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetRawCoindeskData() throws Exception {
        System.out.println("\n=== 整合測試 5: 呼叫 Coindesk 原 API (/api/coindesk/raw) ===");
        MvcResult result = mockMvc.perform(get("/api/coindesk/raw"))
                .andExpect(status().isOk())
                .andReturn();

        String responseJson = result.getResponse().getContentAsString();
        System.out.println("Coindesk 原 API 回傳內容:\n" + responseJson);
    }

    @Test
    void testGetTransformedCoindeskData() throws Exception {
        System.out.println("\n=== 整合測試 6: 呼叫資料轉換 API (/api/coindesk/transformed) ===");
        MvcResult result = mockMvc.perform(get("/api/coindesk/transformed"))
                .andExpect(status().isOk())
                .andReturn();

        String responseJson = result.getResponse().getContentAsString();
        System.out.println("資料轉換 API 回傳內容:\n" + responseJson);
    }
}
