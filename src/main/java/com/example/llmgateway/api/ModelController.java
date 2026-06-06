package com.example.llmgateway.api;

import com.example.llmgateway.domain.ModelInfo;
import com.example.llmgateway.domain.ModelListResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ModelController {
    @GetMapping("/v1/models")
    public ModelListResponse models() {
        return new ModelListResponse(
                "list",
                List.of(new ModelInfo("fast",
                                "model",
                                "llm-gateway"),
                        new ModelInfo("safe",
                                "model2",
                                "llm-gateway2"))
        );
    }
}
