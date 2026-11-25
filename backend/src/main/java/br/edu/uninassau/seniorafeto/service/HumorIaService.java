package br.edu.uninassau.seniorafeto.service;

import br.edu.uninassau.seniorafeto.domain.CheckinHumor;
import br.edu.uninassau.seniorafeto.domain.InteracaoIa;
import br.edu.uninassau.seniorafeto.dto.HumorDtos.CheckinRequest;
import br.edu.uninassau.seniorafeto.dto.HumorDtos.CheckinResposta;
import br.edu.uninassau.seniorafeto.repository.CheckinHumorRepository;
import br.edu.uninassau.seniorafeto.repository.InteracaoIaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Fluxo central do produto: registra o check-in de humor (com transcrição cifrada),
 * chama a IA do Gemini para uma resposta acolhedora e guarda a interação.
 */
@Service
public class HumorIaService {

    private final CheckinHumorRepository checkinRepo;
    private final InteracaoIaRepository interacaoRepo;
    private final GeminiClient gemini;
    private final LgpdSessao lgpd;

    public HumorIaService(CheckinHumorRepository checkinRepo,
                          InteracaoIaRepository interacaoRepo,
                          GeminiClient gemini,
                          LgpdSessao lgpd) {
        this.checkinRepo = checkinRepo;
        this.interacaoRepo = interacaoRepo;
        this.gemini = gemini;
        this.lgpd = lgpd;
    }

    @Transactional
    public CheckinResposta registrar(UUID idosoId, CheckinRequest req) {
        // Habilita a criptografia LGPD nesta conexão/transação.
        lgpd.ativar();

        CheckinHumor checkin = new CheckinHumor();
        checkin.setIdosoId(idosoId);
        checkin.setIndiceHumor(req.indiceHumor());
        checkin.setOrigem(req.origem());
        checkin.setTranscricao(req.relato());   // cifrado pelo @ColumnTransformer
        checkin = checkinRepo.save(checkin);

        String entrada = (req.relato() != null && !req.relato().isBlank())
                ? req.relato()
                : "O idoso registrou humor %d de 5 hoje, sem texto.".formatted(req.indiceHumor());

        GeminiClient.Resposta ia = gemini.gerar(entrada);

        InteracaoIa interacao = new InteracaoIa();
        interacao.setIdosoId(idosoId);
        interacao.setCheckinId(checkin.getId());
        interacao.setEntrada(entrada);          // cifrado pelo @ColumnTransformer
        interacao.setResposta(ia.texto());
        interacao.setModelo(ia.modelo());
        interacao.setTokensEntrada(ia.tokensEntrada());
        interacao.setTokensSaida(ia.tokensSaida());
        interacao = interacaoRepo.save(interacao);

        return new CheckinResposta(checkin.getId(), interacao.getId(),
                req.indiceHumor(), ia.texto());
    }
}
