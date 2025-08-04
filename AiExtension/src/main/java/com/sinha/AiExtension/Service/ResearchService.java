package com.sinha.AiExtension.Service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sinha.AiExtension.Model.ResearchRequest;
import com.sinha.AiExtension.Response.GeminiResponse;
import com.sinha.AiExtension.Response.GeminiResponse.Candidate;

@Service
public class ResearchService {
    @Value("${gemini.api.url}")
    private String geminiUrl;
    @Value("${gemini.api.key}")
    private String apiKey;
    private WebClient webClient;
    private ObjectMapper objectMapper;

    public ResearchService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public String processContent(ResearchRequest request) {

        // Build the prompt
        String prompt = buildPrompt(request);
        // Query the AI model api
        Map<String, Object> requestBody = Map.of(
                "contents", new Object[] {
                        Map.of(
                                "parts", new Object[] {
                                        Map.of("text", prompt)
                                })
                });
        String response = webClient.post().uri(geminiUrl + apiKey).bodyValue(requestBody).retrieve()
                .bodyToMono(String.class).block();
        // Parse the response
        System.out.println("API Response: " + response);
        return extractTextFromResponse(response);
        // Return the response

    }

    /*
     * private String extractTextFromResponse(String response) {
     * if (response == null || response.isEmpty()) {
     * return "Empty or null response received from the API.";
     * }
     * try{
     * GeminiResponse giminiResponse=objectMapper.readValue(response,
     * GeminiResponse.class);
     * if(giminiResponse.getCandidateList() != null &&
     * !giminiResponse.getCandidateList().isEmpty()){
     * Candidate firstCandidate=giminiResponse.getCandidateList().get(0);
     * if(firstCandidate.getContent() != null &&
     * firstCandidate.getContent().getParts() != null &&
     * !firstCandidate.getContent().getParts().isEmpty()){
     * return firstCandidate.getContent().getParts().get(0).getText();
     * }
     * }
     * return "No valid response extracted.";
     * }catch(Exception e){
     * return "Failed to parse response:"+e.getMessage();
     * }
     * }
     */

    private String extractTextFromResponse(String response) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootnode = objectMapper.readTree(response);
            return rootnode.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();
        } catch (Exception e) {
            return "Error processing request:" + e.getMessage();
        }
    }

    private String buildPrompt(ResearchRequest request) {
        StringBuilder prompt = new StringBuilder();
        switch (request.getOperation()) {
            case "summarize":
                prompt.append("Provide a clear and concise summary of the following text in a few sentences:\n\n ");
                break;
            case "suggest":
                prompt.append(
                        "Based on the following content:suggest releated topic and further readings.Format the response with clear heading and bullet points:\n\n");
                break;
            default:
                throw new IllegalArgumentException("Unknown opperation" + request.getOperation());
        }
        prompt.append(request.getContent());
        return prompt.toString();
    }
}