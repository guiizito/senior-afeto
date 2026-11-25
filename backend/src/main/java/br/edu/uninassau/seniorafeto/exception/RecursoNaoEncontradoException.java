package br.edu.uninassau.seniorafeto.exception;

/** Lançada quando um recurso referenciado não existe (resulta em HTTP 404). */
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
