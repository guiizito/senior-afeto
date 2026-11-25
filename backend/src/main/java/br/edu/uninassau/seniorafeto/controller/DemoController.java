package br.edu.uninassau.seniorafeto.controller;

import br.edu.uninassau.seniorafeto.service.GeminiClient;
import org.springframework.web.bind.annotation.*;

/**
 * Endpoint público de demonstração da IA (usado pela landing page e para testes
 * rápidos). Chama o Google Gemini diretamente, sem precisar de login, idoso ou
 * banco de dados. Sem GEMINI_API_KEY, devolve a resposta acolhedora padrão.
 */
@RestController
@RequestMapping("/api/demo")
public class DemoController {

    private final GeminiClient gemini;

    public DemoController(GeminiClient gemini) {
        this.gemini = gemini;
    }

    public record AssistenteRequest(String relato) {}

    public record AssistenteResposta(String respostaAssistente) {}

    @PostMapping("/assistente")
    public AssistenteResposta assistente(@RequestBody(required = false) AssistenteRequest req) {
        String texto = (req == null || req.relato() == null || req.relato().isBlank())
                ? "Olá, gostaria de conversar um pouco."
                : req.relato();
        GeminiClient.Resposta resposta = gemini.gerar(texto);
        return new AssistenteResposta(resposta.texto());
    }
}
