package exchange.easy.api.domain;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CollectPaymentRepository extends JpaRepository<CollectPayment, Long> {
    Optional<CollectPayment> findByPaymentRef(String paymentRef);

    List<CollectPayment> findAllByOrderByCreatedAtDesc();

    long countByStatus(String status);

    @Query("select coalesce(sum(p.amountMinor), 0) from CollectPayment p where p.status = 'SUCCEEDED'")
    long sumSucceededMinor();
}
