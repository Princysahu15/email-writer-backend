package com.email.writer.services;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.email.writer.dtos.EmailRequest;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class EmailGeneratorService {
	
	private final WebClient webClient;
	
	@Value("${gemini.api.url}")
	private String geminiApiUrl;
	
	@Value("${gemini.api.key}")
	private String geminiApiKey;
	
	public EmailGeneratorService(WebClient.Builder webClientBuilder) {
		super();
		this.webClient = webClientBuilder.build();
	}

	public String generateEmailReply(EmailRequest emailRequest) {
		//Build The Prompt
		String prompt = buildPrompt(emailRequest);
		
		//Craft a request
		Map<String, Object> requestBody = Map.of(
				"contents",new Object[] {
						Map.of("parts", new Object[] {
								Map.of("text", prompt)
						})
				}
				);
		
		
		//Do request and get response
//		String response = webClient.post()
//				.uri(geminiApiUrl + geminiApiKey)
//				.header("Content-Type","Application/json")
//				.bodyValue(requestBody)
//				.retrieve()
//				.bodyToMono(String.class)
//				.block();
		
		String response = webClient.post()
		        .uri(geminiApiUrl)
		        .header("x-goog-api-key", geminiApiKey)
		        .header("Content-Type", "application/json")
		        .bodyValue(requestBody)
		        .retrieve()
		        .bodyToMono(String.class)
		        .block();
		
//		String response;
//
//		try {
//		    long startTime = System.currentTimeMillis();
//
//		    response = webClient.post()
//		            .uri(geminiApiUrl)
//		            .header("x-goog-api-key", geminiApiKey)
//		            .header("Content-Type", "application/json")
//		            .bodyValue(requestBody)
//		            .retrieve()
//		            .bodyToMono(String.class)
//		            .block();
//
//		    System.out.println("Gemini response time: "
//		            + (System.currentTimeMillis() - startTime) + " ms");
//
//		} catch (org.springframework.web.reactive.function.client
//		        .WebClientResponseException e) {
//
//		    System.err.println("Gemini HTTP status: " + e.getStatusCode());
//		    System.err.println("Gemini error response: " + e.getResponseBodyAsString());
//
//		    throw e;
//		}
		
		
		//return a extract response
		
		return extractResponseContent(response);
		

	}
	

	private String extractResponseContent(String response) {
		try {
			ObjectMapper mapper = new ObjectMapper();
			JsonNode rootNode = mapper.readTree(response);
			return rootNode.path("candidates")
					.get(0)
					.path("content")
					.path("parts")
					.get(0)
					.path("text")
					.asText();
					
		}catch(Exception e) {
			return "Error processing request: " + e.getMessage();
		}
		
	}
	
	

	private String buildPrompt(EmailRequest emailRequest) {
	
		StringBuilder prompt = new StringBuilder();
		
		prompt.append("Generate a professional email reply for the following email content.Please don't generate a subject line ");
		
		if(emailRequest.getTone() != null && !emailRequest.getTone().isEmpty()) {
			prompt.append("Use a ").append(emailRequest.getTone()).append(" tone.");
		}
		prompt.append("\nOriginal email: \n").append(emailRequest.getEmailContent());
		return prompt.toString();
	}
}
