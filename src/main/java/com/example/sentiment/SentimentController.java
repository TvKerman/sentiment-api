package com.example.sentiment;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SentimentController {
    @GetMapping("/sentiment")
    public Map<String, String> analyzeSentiment(@RequestParam String text) {
        String lowerText = text.toLowerCase();
        String sentiment = "neutral";
        if (lowerText.contains("good") || lowerText.contains("great") || lowerText.contains("love")) {
            sentiment = "positive";
        } else if (lowerText.contains("bad") || lowerText.contains("terrible") || lowerText.contains("hate")) {
            sentiment = "negative";
        }
        return Map.of("input_text", text, "sentiment", sentiment);
    }
}