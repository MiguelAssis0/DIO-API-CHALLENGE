package dio.budgeting.application;

import dio.budgeting.domain.AuditSource;
import dio.budgeting.domain.AuditStatus;
import dio.budgeting.domain.TransactionId;
import dio.budgeting.infrastructure.persistence.entity.TransactionAuditEntity;
import dio.budgeting.infrastructure.persistence.repository.TransactionAuditEntityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class TransactionAuditService {
    private static final Logger log = LoggerFactory.getLogger(TransactionAuditService.class);

    private final TransactionAuditEntityRepository transactionAuditEntityRepository;

    public TransactionAuditService(TransactionAuditEntityRepository transactionAuditEntityRepository) {
        this.transactionAuditEntityRepository = transactionAuditEntityRepository;
    }

    public void success(AuditSource source, String operation, TransactionId transactionId, String message) {
        record(source, operation, transactionId, AuditStatus.SUCCESS, message);
    }

    public void error(AuditSource source, String operation, String message) {
        record(source, operation, null, AuditStatus.ERROR, message);
    }

    private void record(AuditSource source, String operation, TransactionId transactionId, AuditStatus status, String message) {
        var audit = new TransactionAuditEntity(
                null,
                Instant.now(),
                source,
                operation,
                transactionId == null ? null : transactionId.uuid(),
                status,
                message);

        transactionAuditEntityRepository.save(audit);
        log.info("Audit recorded: source={}, operation={}, transactionId={}, status={}",
                source, operation, transactionId == null ? null : transactionId.uuid(), status);
    }
}
