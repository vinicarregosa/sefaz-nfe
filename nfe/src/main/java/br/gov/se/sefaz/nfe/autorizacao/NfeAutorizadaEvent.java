package br.gov.se.sefaz.nfe.autorizacao;

import org.springframework.modulith.events.Externalized;
import java.math.BigDecimal;
import java.util.UUID;

@Externalized("sefaz.nfe.autorizadas::{#this.chaveAcesso()}")
public record NfeAutorizadaEvent(
    UUID nfeId,
    String chaveAcesso,
    String cnpjEmitente,
    String ufDestino,
    BigDecimal valorTotal,
    BigDecimal valorIcms
    )
 {

}
