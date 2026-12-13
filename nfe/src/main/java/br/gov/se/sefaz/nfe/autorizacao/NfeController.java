package br.gov.se.sefaz.nfe.autorizacao;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;


@RestController 
@RequestMapping("/api/v1/nfe")
public class NfeController {

    private final AutorizacaoService autorizacaoService;

    public NfeController(AutorizacaoService autorizacaoService) {
        this.autorizacaoService = autorizacaoService;
    }

    /**
     * Endpoint: POST http://localhost:8080/api/v1/nfe/autorizar
     * @RequestBody diz ao Spring para converter o JSON recebido na requisição
     * automaticamente para o nosso record AutorizarNfeRequest.
     */

    @PostMapping("/autorizar")
    public ResponseEntity<?> autorizar(@RequestBody AutorizarNfeRequest request) {
        try {
            UUID protocolo = autorizacaoService.autorizarNfe(
                    request.chaveAcesso(),
                    request.cnpjEmitente(),
                    request.ufDestino(),
                    request.valorTotal(),
                    request.valorIcms()
            );

            AutorizarNfeResponse response = new AutorizarNfeResponse (
                protocolo,
                request.chaveAcesso(),
                "AUTORIZADA",
                "NF-e autorizada com sucesso e encaminhada para processamento assíncrono."
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErroResponse(e.getMessage()));
        }
    }

    public record AutorizarNfeRequest(
        String chaveAcesso,
        String cnpjEmitente,
        String ufDestino,
        BigDecimal valorTotal,
        BigDecimal valorIcms
    ) {}

    public record AutorizarNfeResponse(
        UUID protocolo,
        String chaveAcesso,
        String status,
        String mensagem
    ) {}

    public record ErroResponse (
        String mensagem
    ) {}
}
