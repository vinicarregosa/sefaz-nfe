package br.gov.se.sefaz.nfe.autorizacao.internal;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface NotaFiscalRepository extends JpaRepository<NotaFiscal, UUID> {
    NotaFiscal existsByChaveAcesso(String chaveAcesso);

}
