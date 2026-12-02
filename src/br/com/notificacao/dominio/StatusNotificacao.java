package br.com.notificacao.dominio;

/** Ciclo de vida de uma notificação: PENDENTE -> ENVIADA | FALHOU. */
public enum StatusNotificacao {
    PENDENTE, ENVIADA, FALHOU
}
