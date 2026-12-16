package br.gov.se.sefaz.notification.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record NfeAutorizadaPayload(
    UUID nfeId,
    String chaveAcesso,
    String cnpjEmitente,
    String ufDestino,
    BigDecimal valorTotal,
    BigDecimal valorIcms
) {

}
