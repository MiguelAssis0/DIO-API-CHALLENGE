package dio.budgeting.infrastructure.persistence.entity;

import dio.budgeting.domain.AuditSource;
import dio.budgeting.domain.AuditStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionAuditEntity {
    @Id
    @GeneratedValue
    private UUID id;

    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    private AuditSource source;

    private String operation;
    private UUID transactionId;

    @Enumerated(EnumType.STRING)
    private AuditStatus status;

    private String message;
}
