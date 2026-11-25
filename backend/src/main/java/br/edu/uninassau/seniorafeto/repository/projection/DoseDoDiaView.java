package br.edu.uninassau.seniorafeto.repository.projection;

import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Dose prevista com o nome do medicamento e o horário do cronograma — é o que
 * o app do idoso precisa mostrar no cartão do lembrete.
 */
public interface DoseDoDiaView {
    UUID getRegistroId();
    String getMedicamento();
    String getDosagem();
    LocalTime getHorario();
    // O driver entrega 'timestamptz' como Instant em consulta nativa; a
    // conversão para o fuso local acontece no DTO.
    Instant getMomentoPrevisto();
    Instant getConfirmadoEm();
    String getStatus();
}
