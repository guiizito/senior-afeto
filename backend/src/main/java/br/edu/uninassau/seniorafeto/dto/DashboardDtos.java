package br.edu.uninassau.seniorafeto.dto;

import java.time.LocalDate;
import java.util.UUID;

/** DTOs do painel do cuidador. */
public final class DashboardDtos {

    private DashboardDtos() {}

    public record Painel(
            UUID idosoId,
            String idoso,
            Adesao adesao,
            Humor humor,
            Rotina rotina
    ) {}

    public record Adesao(
            long dosesPrevistas,
            long dosesConfirmadas,
            double percentualAdesao
    ) {}

    public record Humor(
            double mediaHumor,
            long totalCheckins,
            LocalDate ultimoCheckin
    ) {}

    /** Cumprimento da rotina de atividades nos últimos 7 dias. */
    public record Rotina(
            long atividadesPrevistas,
            long atividadesConcluidas,
            double percentualRotina
    ) {}
}
