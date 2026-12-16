package br.gov.se.sefaz.notification.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "webhook_subscriptions")

public class WebhookSubscription {

    @Id 
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false, length = 14)
    private String cnpjEmitente;

    @Column(nullable = false)
    private String targetUrl;

    @Column (nullable = false)
    private boolean active = true;
    
    @Column (nullable = false)
    private Instant createdAt = Instant.now();

    public WebhookSubscription () {
    }

    public WebhookSubscription(String cnpjEmitente, String targetUrl) {
        this.cnpjEmitente = cnpjEmitente;
        this.targetUrl = targetUrl;
    }

    public UUID getId() {
        return id;
    }
    public String getCnpjEmitente() {
        return cnpjEmitente;
    }
    public String getTargetUrl() {
        return targetUrl;
    }
    public boolean isActive() {
        return active;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }
    
}
