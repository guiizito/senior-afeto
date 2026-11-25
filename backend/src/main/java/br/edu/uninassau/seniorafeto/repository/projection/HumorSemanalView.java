package br.edu.uninassau.seniorafeto.repository.projection;

import java.time.LocalDate;
import java.util.UUID;

/** Projeção da view vw_humor_semanal. */
public interface HumorSemanalView {
    UUID getIdosoId();
    Double getMediaHumor();
    Long getTotalCheckins();
    LocalDate getUltimoCheckin();
}
