package com.example.llmgateway.learning;

public class LearningExamples {
    public String hello(String name) {
        return "hello " + name;
    }

    public int add(int left, int right) {
        return left + right;
    }

    public String chooseProvider(String model) {
        if (model.equals("fast")) {
            return "mock-fast-provider";
        }
        return "mock-safe-provider";
    }
}
