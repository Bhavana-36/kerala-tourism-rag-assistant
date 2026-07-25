package com.tourism.service;

import org.springframework.stereotype.Service;

@Service
public interface OpenAIService {

	//String getAIResponse(String userMessage);

	String getResponse(String string);

}
