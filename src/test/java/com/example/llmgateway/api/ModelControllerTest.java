package com.example.llmgateway.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@SpringBootTest
@AutoConfigureMockMvc
public class ModelControllerTest {
   @Autowired
    private MockMvc mockMvc;
   @Test
    void modelsReturnsModelList() throws Exception {
       mockMvc.perform(get("/v1/models"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.object").value("list"))
               .andExpect(jsonPath("$.data[0].id").value("fast"))
               .andExpect(jsonPath("$.data[0].object").value("model"))
               .andExpect(jsonPath("$.data[0].owned_by").value("llm-gateway"))
               .andExpect(jsonPath("$.data[1].id").value("safe"));

   }
}