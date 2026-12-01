package exchange.easy.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "customer")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "qx_uid", nullable = false, unique = true, length = 64)
    private String qxUid;

    @Column(name = "first_name", nullable = false, length = 80)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 80)
    private String lastName;

    @Column(nullable = false, length = 32)
    private String phone;

    @Column(length = 120)
    private String email;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "bvn_on_file", nullable = false)
    private boolean bvnOnFile;

    @Column(name = "bvn_last4", length = 4)
    private String bvnLast4;

    @Column(name = "bvn_phone_masked", length = 32)
    private String bvnPhoneMasked;

    @Column(name = "exng_minor", nullable = false)
    private long exngMinor;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() {
        return id;
    }

    public String getQxUid() {
        return qxUid;
    }

    public void setQxUid(String qxUid) {
        this.qxUid = qxUid;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isBvnOnFile() {
        return bvnOnFile;
    }

    public void setBvnOnFile(boolean bvnOnFile) {
        this.bvnOnFile = bvnOnFile;
    }

    public String getBvnLast4() {
        return bvnLast4;
    }

    public void setBvnLast4(String bvnLast4) {
        this.bvnLast4 = bvnLast4;
    }

    public String getBvnPhoneMasked() {
        return bvnPhoneMasked;
    }

    public void setBvnPhoneMasked(String bvnPhoneMasked) {
        this.bvnPhoneMasked = bvnPhoneMasked;
    }

    public long getExngMinor() {
        return exngMinor;
    }

    public void setExngMinor(long exngMinor) {
        this.exngMinor = exngMinor;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
