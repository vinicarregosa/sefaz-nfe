package br.gov.se.sefaz.nfe.autorizacao.internal;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notas_fiscais")

public class NotaFiscal {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false, unique = true, length = 44)
    private String chaveAcesso;

    @Column(nullable = false, length = 14)
    private String cnpjEmitente;

    @Column(nullable = false, length = 2)
    private String ufDestino;

    @Column(nullable = false)
    private BigDecimal valorTotal;

    @Column (nullable = false)
    private BigDecimal valorIcms;

    @Column (nullable = false)
    private String status;

    @Column(nullable = false)
    private LocalDateTime dataAutorizacao;


private NotaFiscal(){

}

private NotaFiscal(String chaveAcesso, String cnpjEmitente, String ufDestino, BigDecimal valorTotal, BigDecimal valorIcms, String status, LocalDateTime dataAutorizacao) {
    this.chaveAcesso = chaveAcesso;
    this.cnpjEmitente = cnpjEmitente;
    this.ufDestino = ufDestino;
    this.valorTotal = valorTotal;
    this.valorIcms = valorIcms;
    this.status = "AUTORIZADA";
    this.dataAutorizacao = LocalDateTime.now();
} 
    public UUID getId() { 
        return id; 
    }
    public String getChaveAcesso() { 
        return chaveAcesso; 
    }
    public String getCnpjEmitente() { 
        return cnpjEmitente; 
    }
    public String getUfDestino() { 
        return ufDestino; 
    }
    public BigDecimal getValorTotal() { 
        return valorTotal; 
    }
    public BigDecimal getValorIcms() { 
        return valorIcms; 
    }
    public String getStatus() {
         return status;
         }
    public LocalDateTime getDataAutorizacao() { 
        return dataAutorizacao; 
    }

}

