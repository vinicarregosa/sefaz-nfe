package br.gov.se.sefaz.notification;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "notification_logs",
    uniqueConstraints = @UniqueConstraint(columnNames = {"nfeId, subscriptionId"})
)

public class NotificationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false)
    private UUID nfeId;

    @Column(nullable = false)
    private UUID subscriptionId;

    @Column (nullable = false, length = 44)
    private String chaveAcesso;

    @Column (nullable = false)
    private String status;

    private Integer httpStatusCode;

    @Column (nullable = false, length = 500)
    private String errorMessage;

    @Column (nullable = false)
    private Instant processedAt = Instant.now();

    public NotificationLog() {
    }

    public static NotificationLog sucess(UUID nfeId, UUID subscriptionId, String chaveAcesso, int httpStatus ) {
        NotificationLog log = new NotificationLog();
        log.nfeId = nfeId;
        log.subscriptionId = subscriptionId;
        log.chaveAcesso = chaveAcesso;
        log.status = "SENT";
        log.httpStatusCode = httpStatus;
        return log;
    }
    public static NotificationLog failure(UUID nfeId, UUID subscriptionId, String chaveAcesso, int httpStatus, String error) {
        NotificationLog log = new NotificationLog();
        log.nfeId = nfeId;
        log.subscriptionId = subscriptionId;
        log.chaveAcesso = chaveAcesso;
        log.status = "FAILED";
        log.httpStatusCode = httpStatus;
        log.errorMessage = (error != null && error.length() > 500) ? error.substring(0, 500) : error;
        return log;
    }

    public UUID getId() {
        return id;
    }
    public UUID getNfeId() {
        return nfeId; 
    }
    public String getStatus() {
        return status;
    } 
}
