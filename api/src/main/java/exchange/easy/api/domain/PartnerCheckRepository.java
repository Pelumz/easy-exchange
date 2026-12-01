package exchange.easy.api.domain;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartnerCheckRepository extends JpaRepository<PartnerCheck, Long> {
    Optional<PartnerCheck> findByCode(String code);

    List<PartnerCheck> findAllByOrderByCodeAsc();
}
