package com.example.llmgateway.domain;
import com.fasterxml.jackson.annotation.JsonProperty;
public record ModelInfo (String id,String object ,@JsonProperty("owned_by")String ownedBy){
}
