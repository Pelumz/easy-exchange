package exchange.easy.api.domain;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, Long> {
    List<Card> findByCustomerIdOrderByIssuedAtDesc(Long customerId);

    Optional<Card> findByRequestRef(String requestRef);

    long countByStatus(String status);

    List<Card> findAllByOrderByIssuedAtDesc();
}
