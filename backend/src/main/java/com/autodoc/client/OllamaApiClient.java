package com.autodoc.client;

import com.autodoc.config.OllamaConfig;
import com.autodoc.exception.LlmApiException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OllamaApiClient {

    private final OllamaConfig ollama;
    private final ObjectMapper objectMapper;

    public OllamaApiClient(OllamaConfig ollama, ObjectMapper objectMapper) {
        this.ollama = ollama;
        this.objectMapper = objectMapper;
    }

    /**
     * Sends a prompt to Ollama and retrieves the generated response.
     * Response is streamed and concatenated.
     *
     * @param prompt The prompt to send to the model
     * @return The complete generated response from Ollama
     * @throws LlmApiException if the request fails
     */
    public String generate(String prompt) throws LlmApiException {
        return generate(prompt, ollama.getModel());
    }

    /**
     * Sends a prompt to Ollama with a specific model.
     *
     * @param prompt The prompt text
     * @param model The model to use
     * @return The complete generated response
     * @throws LlmApiException if the request fails
     */
    public String generate(String prompt, String model) throws LlmApiException {
        try {
            OllamaRequest request = OllamaRequest.builder()
                .model(model)
                .prompt(prompt)
                .temperature(ollama.getTemperature())
                .topP(ollama.getTopP())
                .repeatPenalty(ollama.getRepeatPenalty())
                .numPredict(ollama.getMaxTokens())
                .build();

            return executeRequest(request);
        } catch (Exception e) {
            log.error("Failed to generate response from Ollama", e);
            throw new LlmApiException("Ollama API request failed: " + e.getMessage(), e);
        }
    }

    /**
     * Executes a request to Ollama API with streaming support.
     *
     * @param request The OllamaRequest object
     * @return The concatenated response
     * @throws IOException if I/O error occurs
     */
    private String executeRequest(OllamaRequest request) throws IOException {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(ollama.getModelFullPath());
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setConnectTimeout((int) TimeUnit.SECONDS.toMillis(ollama.getRequestTimeout()));
            connection.setReadTimeout((int) TimeUnit.SECONDS.toMillis(ollama.getRequestTimeout()));
            connection.setDoOutput(true);

            // Write request body
            String jsonRequest = objectMapper.writeValueAsString(request);
            try (var os = connection.getOutputStream()) {
                os.write(jsonRequest.getBytes());
                os.flush();
            }

            // Check response code
            int responseCode = connection.getResponseCode();
            if (responseCode != 200) {
                String errorBody = readErrorStream(connection);
                throw new IOException("Ollama API returned status " + responseCode + ": " + errorBody);
            }

            // Read streaming response
            return readStreamingResponse(connection);

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * Reads streaming response from Ollama (JSON lines format).
     * Each line is a JSON object with a "response" field.
     *
     * @param connection The HTTP connection
     * @return Concatenated response text
     * @throws IOException if reading fails
     */
    private String readStreamingResponse(HttpURLConnection connection) throws IOException {
        StringBuilder result = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(connection.getInputStream()))) {

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    OllamaResponse response = objectMapper.readValue(line, OllamaResponse.class);
                    if (response.getResponse() != null) {
                        result.append(response.getResponse());
                    }

                    // If done, break early
                    if (response.isDone()) {
                        log.debug("Ollama generation complete. Total tokens: {}", 
                            response.getEvalCount());
                        break;
                    }
                } catch (Exception e) {
                    log.warn("Error parsing Ollama response line: {}", line, e);
                }
            }
        }

        return result.toString().trim();
    }

    /**
     * Reads error response from HTTP connection.
     *
     * @param connection The HTTP connection
     * @return Error message from response body
     */
    private String readErrorStream(HttpURLConnection connection) {
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(connection.getErrorStream()))) {
            StringBuilder error = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                error.append(line);
            }
            return error.toString();
        } catch (IOException e) {
            return "Unable to read error details";
        }
    }

    /**
     * Checks if Ollama service is available.
     *
     * @return true if Ollama is reachable
     */
    public boolean isAvailable() {
        try {
            URL url = new URL(ollama.getBaseUrl() + "/api/tags");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            int responseCode = connection.getResponseCode();
            connection.disconnect();
            return responseCode == 200;
        } catch (Exception e) {
            log.warn("Ollama service not available at {}: {}", ollama.getBaseUrl(), e.getMessage());
            return false;
        }
    }

    /**
     * Gets list of available models from Ollama.
     *
     * @return Models response as JSON string
     * @throws LlmApiException if request fails
     */
    public String listModels() throws LlmApiException {
        try {
            URL url = new URL(ollama.getBaseUrl() + "/api/tags");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout((int) TimeUnit.SECONDS.toMillis(ollama.getRequestTimeout()));
            connection.setReadTimeout((int) TimeUnit.SECONDS.toMillis(ollama.getRequestTimeout()));

            int responseCode = connection.getResponseCode();
            if (responseCode != 200) {
                throw new IOException("Failed to list models: HTTP " + responseCode);
            }

            try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                return response.toString();
            }
        } catch (Exception e) {
            throw new LlmApiException("Failed to list Ollama models: " + e.getMessage(), e);
        }
    }
}
