package com.movie.booking.service;

public interface LLMService {
    String getLLMResponse(String prompt, String fallbackContext);
}
