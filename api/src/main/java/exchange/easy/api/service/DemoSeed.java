package exchange.easy.api.service;

import exchange.easy.api.config.EasyProperties;
import exchange.easy.api.domain.Card;
import exchange.easy.api.domain.CardRepository;
import exchange.easy.api.domain.CollectPayment;
import exchange.easy.api.domain.CollectPaymentRepository;
import exchange.easy.api.domain.Customer;
import exchange.easy.api.domain.CustomerRepository;
import exchange.easy.api.domain.LedgerEntry;
import exchange.easy.api.domain.LedgerEntryRepository;
import exchange.easy.api.domain.PartnerCheck;
import exchange.easy.api.domain.PartnerCheckRepository;
import exchange.easy.api.domain.StaffUser;
import exchange.easy.api.domain.StaffUserRepository;
import java.time.Instant;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoSeed implements ApplicationRunner {
    private final EasyProperties props;
    private final StaffUserRepository staff;
    private final CustomerRepository customers;
    private final CardRepository cards;
    private final LedgerEntryRepository ledger;
    private final CollectPaymentRepository payments;
    private final PartnerCheckRepository partners;
    private final PasswordEncoder encoder;

    public DemoSeed(
            EasyProperties props,
            StaffUserRepository staff,
            CustomerRepository customers,
            CardRepository cards,
            LedgerEntryRepository ledger,
            CollectPaymentRepository payments,
            PartnerCheckRepository partners,
            PasswordEncoder encoder) {
        this.props = props;
        this.staff = staff;
        this.customers = customers;
        this.cards = cards;
        this.ledger = ledger;
        this.payments = payments;
        this.partners = partners;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!props.isSeedDemoData() || staff.count() > 0) {
            return;
        }
        seedStaff("owner@easyexchange.demo", "Ada", "Okoro", "OWNER");
        seedStaff("ops@easyexchange.demo", "Chidi", "Eze", "OPS");
        seedStaff("support@easyexchange.demo", "Funke", "Adeyemi", "SUPPORT");

        Customer ada = customer("ee-demo-ada", "Ada", "Mensah", "08030001001", "ada@demo.easy", true, 250_000_00L);
        Customer emeka = customer("ee-demo-emeka", "Emeka", "Okafor", "08030001002", "emeka@demo.easy", true, 80_000_00L);
        customer("ee-demo-pending", "Tunde", "Bakare", "08030001003", "tunde@demo.easy", false, 5_000_00L);

        mint(ada, 250_000_00L, "Opening EXNG mint");
        mint(emeka, 80_000_00L, "Opening EXNG mint");

        Card card = new Card();
        card.setCustomer(emeka);
        card.setRequestRef("CRQ-20261201-00001");
        card.setBrand("VISA");
        card.setLast4("0329");
        card.setStatus("ACTIVE");
        card.setPanMasked("400000******0329");
        card.setExpiry(YearMonth.now().plusYears(3).format(DateTimeFormatter.ofPattern("MM/yyyy")));
        card.setCvvSealed("847");
        card.setRevealedOnce(false);
        card.setFrozen(false);
        cards.save(card);

        CollectPayment paid = new CollectPayment();
        paid.setPaymentRef("COL-SEED01");
        paid.setCustomer(ada);
        paid.setAmountMinor(12_500_00L);
        paid.setStatus("SUCCEEDED");
        paid.setMerchantName("Lagos Market Hub");
        paid.setOtpChallenge(false);
        paid.setSettlementStatus("PAID");
        paid.setConfirmedAt(Instant.now().minusSeconds(3600));
        paid.setSettledAt(Instant.now().minusSeconds(3500));
        payments.save(paid);

        Instant now = Instant.now();
        partner("WAYABANK_TOKEN", "Issuer token", "PASSED", "Demo token valid", now);
        partner("STATIC_VA", "Static virtual account", "PASSED", "Account create + read OK", now);
        partner("CARD_SETTINGS", "Card settings fingerprint", "PASSED", "Key fingerprint matched", now);
        partner("BVN_PUSH", "BVN webhook store", "PASSED", "stored:true on sandbox customer", now);
        partner("COLLECT_SANDBOX", "Collect sandbox", "PASSED", "Ready for live smoke", now);
        partner("SMS", "OTP SMS providers", "SKIPPED", "Demo mode uses fixed OTP", now);

        // Align merchant held naira with liability for a clean OK backing on first boot.
        long liability = customers.sumExngMinor();
        props.setMerchantNairaHeld(liability);
    }

    private void seedStaff(String email, String first, String last, String role) {
        StaffUser u = new StaffUser();
        u.setEmail(email);
        u.setFirstName(first);
        u.setLastName(last);
        u.setRole(role);
        u.setPasswordHash(encoder.encode("EasyPass123!"));
        u.setActive(true);
        staff.save(u);
    }

    private Customer customer(String uid, String first, String last, String phone, String email,
                              boolean bvn, long exng) {
        Customer c = new Customer();
        c.setQxUid(uid);
        c.setFirstName(first);
        c.setLastName(last);
        c.setPhone(phone);
        c.setEmail(email);
        c.setStatus("ACTIVE");
        c.setBvnOnFile(bvn);
        if (bvn) {
            c.setBvnLast4("2222");
            c.setBvnPhoneMasked("******" + phone.substring(phone.length() - 4));
        }
        c.setExngMinor(exng);
        return customers.save(c);
    }

    private void mint(Customer c, long amount, String note) {
        LedgerEntry e = new LedgerEntry();
        e.setJournalRef("MINT-" + c.getQxUid().substring(3).toUpperCase());
        e.setCustomerId(c.getId());
        e.setPurpose("DEPOSIT_MINT");
        e.setDirection("CREDIT");
        e.setAmountMinor(amount);
        e.setBalanceAfter(c.getExngMinor());
        e.setNote(note);
        ledger.save(e);
    }

    private void partner(String code, String label, String status, String detail, Instant now) {
        PartnerCheck p = new PartnerCheck();
        p.setCode(code);
        p.setLabel(label);
        p.setStatus(status);
        p.setDetail(detail);
        p.setCheckedAt(now);
        partners.save(p);
    }
}
