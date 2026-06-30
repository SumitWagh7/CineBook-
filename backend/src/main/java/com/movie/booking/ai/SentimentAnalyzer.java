package com.movie.booking.ai;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class SentimentAnalyzer {

    private final Map<String, Double> sentimentLexicon;

    public SentimentAnalyzer() {
        sentimentLexicon = new HashMap<>();

        sentimentLexicon.put("amazing", 1.0);
        sentimentLexicon.put("awesome", 1.0);
        sentimentLexicon.put("great", 0.8);
        sentimentLexicon.put("excellent", 0.9);
        sentimentLexicon.put("good", 0.5);
        sentimentLexicon.put("love", 0.9);
        sentimentLexicon.put("loved", 0.9);
        sentimentLexicon.put("fantastic", 0.9);
        sentimentLexicon.put("beautiful", 0.7);
        sentimentLexicon.put("thrilling", 0.8);
        sentimentLexicon.put("masterpiece", 1.0);
        sentimentLexicon.put("enjoyed", 0.7);
        sentimentLexicon.put("spectacular", 0.9);
        sentimentLexicon.put("cool", 0.5);
        sentimentLexicon.put("fun", 0.6);
        sentimentLexicon.put("superb", 0.9);

        sentimentLexicon.put("worst", -1.0);
        sentimentLexicon.put("terrible", -0.9);
        sentimentLexicon.put("boring", -0.8);
        sentimentLexicon.put("waste", -0.9);
        sentimentLexicon.put("bad", -0.6);
        sentimentLexicon.put("awful", -0.9);
        sentimentLexicon.put("poor", -0.6);
        sentimentLexicon.put("horrible", -0.9);
        sentimentLexicon.put("disappointed", -0.7);
        sentimentLexicon.put("disappointing", -0.7);
        sentimentLexicon.put("hate", -0.8);
        sentimentLexicon.put("hated", -0.8);
        sentimentLexicon.put("slow", -0.4);
        sentimentLexicon.put("predictable", -0.5);
        sentimentLexicon.put("cheap", -0.5);
        sentimentLexicon.put("annoying", -0.6);
    }

    public double analyze(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0.0;
        }

        String cleanedText = text.toLowerCase()
                .replaceAll("[^a-zA-Z\\s]", " ")
                .replaceAll("\\s+", " ");
        String[] words = cleanedText.split(" ");

        double totalScore = 0.0;
        int matchCount = 0;

        for (String word : words) {
            if (sentimentLexicon.containsKey(word)) {
                totalScore += sentimentLexicon.get(word);
                matchCount++;
            }
        }

        if (matchCount == 0) {
            return 0.0;
        }

        double rawScore = totalScore / matchCount;

        return Math.max(-1.0, Math.min(1.0, rawScore));
    }
}
