package br.edu.uninassau.seniorafeto.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Endpoint de saúde/boas-vindas da API. */
@RestController
public class RootController {

    @GetMapping("/")
    public Map<String, String> raiz() {
        return Map.of(
                "aplicacao", "Sénior Afeto — API",
                "status", "online",
                "documentacao", "Veja o README para a lista de endpoints."
        );
    }
}
