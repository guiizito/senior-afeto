package br.edu.uninassau.seniorafeto.repository.projection;

import java.util.UUID;

/** Projeção da view vw_adesao_semanal. */
public interface AdesaoSemanalView {
    UUID getIdosoId();
    String getIdoso();
    Long getDosesPrevistas();
    Long getDosesConfirmadas();
    Double getPercentualAdesao();
}
