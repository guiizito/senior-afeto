package br.edu.uninassau.seniorafeto.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Cliente da API do Google Gemini. Aplica o System Prompt gerontológico e retorna
 * a resposta acolhedora. Se a chave da API não estiver configurada (ex.: ambiente
 * de demonstração), devolve uma resposta empática padrão para não quebrar o fluxo.
 */
@Component
public class GeminiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

    private final RestClient restClient;
    private final String baseUrl;
    private final String apiKey;
    private final String modelo;
    private final String systemPrompt;

    public GeminiClient(RestClient restClient,
                        @Value("${senior-afeto.gemini.base-url}") String baseUrl,
                        @Value("${senior-afeto.gemini.api-key}") String apiKey,
                        @Value("${senior-afeto.gemini.modelo}") String modelo,
                        @Value("${senior-afeto.gemini.system-prompt}") String systemPrompt) {
        this.restClient = restClient;
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.modelo = modelo;
        this.systemPrompt = systemPrompt;
    }

    public record Resposta(String texto, Integer tokensEntrada, Integer tokensSaida, String modelo) {}

    public Resposta gerar(String entradaIdoso) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("GEMINI_API_KEY não configurada — usando resposta acolhedora padrão (modo demonstração).");
            return respostaPadrao();
        }

        Map<String, Object> corpo = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", systemPrompt))),
                "contents", List.of(Map.of(
                        "role", "user",
                        "parts", List.of(Map.of("text", entradaIdoso))
                ))
        );

        try {
            String url = "%s/models/%s:generateContent?key=%s".formatted(baseUrl, modelo, apiKey);
            JsonNode resp = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(corpo)
                    .retrieve()
                    .body(JsonNode.class);

            String texto = resp.path("candidates").path(0)
                    .path("content").path("parts").path(0).path("text").asText("");
            Integer tokensIn = resp.path("usageMetadata").path("promptTokenCount").isMissingNode()
                    ? null : resp.path("usageMetadata").path("promptTokenCount").asInt();
            Integer tokensOut = resp.path("usageMetadata").path("candidatesTokenCount").isMissingNode()
                    ? null : resp.path("usageMetadata").path("candidatesTokenCount").asInt();

            if (texto.isBlank()) {
                return respostaPadrao();
            }
            return new Resposta(texto.trim(), tokensIn, tokensOut, modelo);

        } catch (Exception e) {
            log.error("Falha ao chamar a API do Gemini: {}", e.getMessage());
            return respostaPadrao();
        }
    }

    private Resposta respostaPadrao() {
        return new Resposta(
                "Estou aqui com você. Respire fundo e lembre-se: cada dia é uma nova "
                        + "oportunidade de cuidar de si com carinho.",
                null, null, modelo + " (fallback)");
    }
}
