package com.example.llmgateway.learning;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LearningExamplesTests {
    @Test
    void helloReturnsGreeting() {
        LearningExamples examples = new LearningExamples();
        String result = examples.hello("java");
        assertEquals("hello java", result);
    }
    @Test
    void chooseProviderRoutesFastModel() {
        LearningExamples examples = new LearningExamples();

        String provider = examples.chooseProvider("fast");

        assertEquals("mock-fast-provider", provider);
    }

    @Test
    void chooseProviderFallsBackToSafeProvider() {
        LearningExamples examples = new LearningExamples();

        String provider = examples.chooseProvider("unknown");

        assertEquals("mock-safe-provider", provider);
    }
    @Test
    void addReturnsSum() {
        LearningExamples examples = new LearningExamples();

        int result = examples.add(2, 3);

        assertEquals(5, result);
    }
}
