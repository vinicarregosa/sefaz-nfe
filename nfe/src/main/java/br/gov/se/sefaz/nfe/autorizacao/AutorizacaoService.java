package br.gov.se.sefaz.nfe.autorizacao;

import br.gov.se.sefaz.nfe.autorizacao.internal.NotaFiscal;
import br.gov.se.sefaz.nfe.autorizacao.internal.NotaFiscalRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class AutorizacaoService {

    private final NotaFiscalRepository repository;
    private final ApplicationEventPublisher events;

    public AutorizacaoService(NotaFiscalRepository repository, ApplicationEventPublisher events) {
        this.repository = repository;
        this.events = events;
    }

    @Transactional
    public UUID autorizarNfe(String chaveAcesso, String cnpjEmitente, String ufDestino, 
        BigDecimal valorTotal, BigDecimal valorIcms) {
            if (repository.existsByChaveAcesso(chaveAcesso)) {
                throw new IllegalArgumentException("Rejeição: Chave de acesso já autorizada anteriormente.");
            }

        NotaFiscal novaNota = new NotaFiscal(chaveAcesso, cnpjEmitente, ufDestino, valorTotal, valorIcms);
        NotaFiscal notaSalva = repository.save(novaNota);

        NfeAutorizadaEvent evento = new NfeAutorizadaEvent(
            notaSalva.getId(),
            notaSalva.getChaveAcesso(),
            notaSalva.getCnpjEmitente(),
            notaSalva.getUfDestino(),
            notaSalva.getValorTotal(),
            notaSalva.getValorIcms()
        );

        events.publishEvent(evento);

        return notaSalva.getId();
        } 
    }

        


