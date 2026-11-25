package br.edu.uninassau.seniorafeto.repository.projection;

import java.util.UUID;

/** Projeção da view vw_rotina_semanal (cumprimento das atividades da semana). */
public interface RotinaSemanalView {
    UUID getIdosoId();
    String getIdoso();
    Long getAtividadesPrevistas();
    Long getAtividadesConcluidas();
    Double getPercentualRotina();
}
