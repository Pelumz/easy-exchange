package exchange.easy.api.domain;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByQxUid(String qxUid);

    List<Customer> findAllByOrderByCreatedAtDesc();

    @Query("select coalesce(sum(c.exngMinor), 0) from Customer c")
    long sumExngMinor();
}
