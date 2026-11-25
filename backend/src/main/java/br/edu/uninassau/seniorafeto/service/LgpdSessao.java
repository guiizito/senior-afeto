package br.edu.uninassau.seniorafeto.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Define a chave de criptografia LGPD na sessão/conexão atual do banco
 * (app.chave_lgpd), usada pelas funções lgpd_cifrar/lgpd_decifrar.
 *
 * Deve ser chamada DENTRO de um método @Transactional, antes de ler/gravar
 * entidades com colunas sensíveis cifradas (perfil_idoso, checkin_humor, interacao_ia),
 * para que o SET valha na mesma conexão da transação.
 */
@Component
public class LgpdSessao {

    @PersistenceContext
    private EntityManager em;

    private final String chave;

    public LgpdSessao(@Value("${senior-afeto.lgpd.chave}") String chave) {
        this.chave = chave;
    }

    public void ativar() {
        em.createNativeQuery("SELECT set_config('app.chave_lgpd', :chave, false)")
                .setParameter("chave", chave)
                .getSingleResult();
    }
}
