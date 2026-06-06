package com.example.llmgateway.domain;
import java.util.List;
public record ModelListResponse (String object,List<ModelInfo> data){
}
