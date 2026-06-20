package dio.budgeting.infrastructure.persistence.repository;

import dio.budgeting.infrastructure.persistence.entity.TransactionAuditEntity;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface TransactionAuditEntityRepository extends CrudRepository<TransactionAuditEntity, UUID> {
}
