package br.gov.se.sefaz.nfe.fiscalizacao;

import br.gov.se.sefaz.nfe.autorizacao.NfeAutorizadaEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class MalhaFiscalListener {

    private static final Logger log = LoggerFactory.getLogger(MalhaFiscalListener.class);

    private static final BigDecimal LIMITE_ALTO_VALOR = new BigDecimal("10000.00");

    @KafkaListener(topics = "sefaz-nfe-autorizadas", groupId = "sefaz-malha-fiscal-group")
    public void analisarNotaAutorizada(NfeAutorizadaEvent evento) {
        log.info("=================================================================");
        log.info("[MALHA FISCAL - KAFKA] Evento recebido de forma assíncrona!");
        log.info("Chave de Acesso: {} | CNPJ Emitente: {} | UF Destino: {}",
                evento.chaveAcesso(), evento.cnpjEmitente(), evento.ufDestino());
        log.info("Valor Total: R$ {} | ICMS Destacado: R$ {}",
                evento.valorTotal(), evento.valorIcms());

        boolean operacaoInterestadual = !"SE".equalsIgnoreCase(evento.ufDestino());

        boolean altoValor = evento.valorTotal().compareTo(LIMITE_ALTO_VALOR) > 0;

        if (operacaoInterestadual && altoValor) {
            log.warn("[ALERTA MALHA FINA] Nota {} retida para auditoria prioritária: " +
                            "Operação Interestadual (destino {}) + Alto Valor (R$ {})!",
                    evento.chaveAcesso(), evento.ufDestino(), evento.valorTotal());

        } else if (operacaoInterestadual) {
            log.info("[AUDITORIA] Operação interestadual (SE -> {}) registrada para conferência de DIFAL.",
                    evento.ufDestino());

        } else {
            log.info("[AUDITORIA] Operação interna (SE) dentro da normalidade. Liberada.");
        }

        log.info("=================================================================");
    }
}