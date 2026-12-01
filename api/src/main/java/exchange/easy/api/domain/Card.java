package exchange.easy.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "card")
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "request_ref", nullable = false, unique = true, length = 40)
    private String requestRef;

    @Column(nullable = false, length = 16)
    private String brand;

    @Column(nullable = false, length = 4)
    private String last4;

    @Column(nullable = false, length = 24)
    private String status;

    @Column(name = "pan_masked", nullable = false, length = 32)
    private String panMasked;

    @Column(nullable = false, length = 7)
    private String expiry;

    @Column(name = "cvv_sealed", length = 8)
    private String cvvSealed;

    @Column(name = "revealed_once", nullable = false)
    private boolean revealedOnce;

    @Column(nullable = false)
    private boolean frozen;

    @Column(name = "issued_at", nullable = false)
    private Instant issuedAt = Instant.now();

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public String getRequestRef() {
        return requestRef;
    }

    public void setRequestRef(String requestRef) {
        this.requestRef = requestRef;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getLast4() {
        return last4;
    }

    public void setLast4(String last4) {
        this.last4 = last4;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPanMasked() {
        return panMasked;
    }

    public void setPanMasked(String panMasked) {
        this.panMasked = panMasked;
    }

    public String getExpiry() {
        return expiry;
    }

    public void setExpiry(String expiry) {
        this.expiry = expiry;
    }

    public String getCvvSealed() {
        return cvvSealed;
    }

    public void setCvvSealed(String cvvSealed) {
        this.cvvSealed = cvvSealed;
    }

    public boolean isRevealedOnce() {
        return revealedOnce;
    }

    public void setRevealedOnce(boolean revealedOnce) {
        this.revealedOnce = revealedOnce;
    }

    public boolean isFrozen() {
        return frozen;
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(Instant issuedAt) {
        this.issuedAt = issuedAt;
    }
}
