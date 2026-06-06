package com.example.llmgateway.api;

import com.example.llmgateway.service.ChatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ChatCompletionControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void chatCompletionReturnsOpenAiStyleResponse() throws Exception {
        mockMvc.perform(post("/v1/chat/completions").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "model": "fast",
                                  "messages": [
                                    {
                                      "role": "user",
                                      "content": "hello"
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.object").value("chat.completion"))
                .andExpect(jsonPath("$.model").value("fast"))
                .andExpect(jsonPath("$.provider").value("FAST"))
                .andExpect(jsonPath("$.requestId").exists())
                .andExpect(jsonPath("$.choices[0].index").value(0))
                .andExpect(jsonPath("$.choices[0].message.role").value("assistant"))
                .andExpect(jsonPath("$.choices[0].message.content").value("mock response from fast provider"))
                .andExpect(jsonPath("$.choices[0].finish_reason").value("stop"));
    }
}
