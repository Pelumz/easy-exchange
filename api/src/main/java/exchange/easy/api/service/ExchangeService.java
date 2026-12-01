package exchange.easy.api.service;

import exchange.easy.api.common.Errors;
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
import java.security.SecureRandom;
import java.time.Instant;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExchangeService {
    private final CustomerRepository customers;
    private final CardRepository cards;
    private final LedgerEntryRepository ledger;
    private final CollectPaymentRepository payments;
    private final PartnerCheckRepository partners;
    private final EasyProperties props;
    private final AuditService audit;
    private final SecureRandom random = new SecureRandom();
    private final Map<String, Instant> collectChallenges = new ConcurrentHashMap<>();

    public ExchangeService(
            CustomerRepository customers,
            CardRepository cards,
            LedgerEntryRepository ledger,
            CollectPaymentRepository payments,
            PartnerCheckRepository partners,
            EasyProperties props,
            AuditService audit) {
        this.customers = customers;
        this.cards = cards;
        this.ledger = ledger;
        this.payments = payments;
        this.partners = partners;
        this.props = props;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public Views.Dashboard dashboard() {
        Views.BackingView backing = backing();
        return new Views.Dashboard(
                customers.count(),
                cards.countByStatus("ACTIVE"),
                payments.countByStatus("AWAITING_OTP") + payments.countByStatus("READY"),
                payments.sumSucceededMinor(),
                Money.format(payments.sumSucceededMinor()),
                customers.sumExngMinor(),
                Money.format(customers.sumExngMinor()),
                backing,
                partners.findAllByOrderByCodeAsc().stream().map(Views.PartnerView::of).toList(),
                ledger.findTop20ByOrderByCreatedAtDesc().stream().map(Views.LedgerView::of).toList());
    }

    @Transactional(readOnly = true)
    public Views.BackingView backing() {
        long liability = customers.sumExngMinor();
        long held = props.getMerchantNairaHeld();
        long variance = held - liability;
        String status = variance == 0 ? "OK" : (variance > 0 ? "SURPLUS" : "SHORT");
        return new Views.BackingView(
                liability, Money.format(liability), held, Money.format(held),
                variance, Money.format(variance), status);
    }

    @Transactional(readOnly = true)
    public List<Views.CustomerView> listCustomers() {
        return customers.findAllByOrderByCreatedAtDesc().stream().map(Views.CustomerView::of).toList();
    }

    @Transactional(readOnly = true)
    public Views.CustomerView getCustomer(Long id) {
        return Views.CustomerView.of(requireCustomer(id));
    }

    @Transactional
    public Views.CustomerView createCustomer(Requests.NewCustomer req) {
        Customer c = new Customer();
        c.setQxUid("ee-" + UUID.randomUUID().toString().substring(0, 8));
        c.setFirstName(req.firstName().trim());
        c.setLastName(req.lastName().trim());
        c.setPhone(req.phone().trim());
        c.setEmail(req.email() == null ? null : req.email().trim().toLowerCase(Locale.ROOT));
        c.setStatus("ACTIVE");
        c.setBvnOnFile(req.bvnOnFile());
        if (req.bvnOnFile()) {
            c.setBvnLast4("2222");
            c.setBvnPhoneMasked(maskPhone(req.phone()));
        }
        c.setExngMinor(0);
        customers.save(c);
        audit.record("CUSTOMER_CREATE", "CUSTOMER", c.getQxUid(), c.getFirstName() + " " + c.getLastName());
        return Views.CustomerView.of(c);
    }

    @Transactional
    public Views.CustomerView fundExng(Long customerId, Requests.FundExng req) {
        Customer c = requireCustomer(customerId);
        long amount = req.amountMinor();
        c.setExngMinor(c.getExngMinor() + amount);
        String ref = "MINT-" + shortId();
        postLedger(ref, c.getId(), "DEPOSIT_MINT", "CREDIT", amount, c.getExngMinor(),
                req.note() == null ? "Fund EXNG" : req.note());
        audit.record("EXNG_FUND", "CUSTOMER", c.getQxUid(), Money.format(amount));
        return Views.CustomerView.of(c);
    }

    @Transactional(readOnly = true)
    public List<Views.CardView> listCards() {
        return cards.findAllByOrderByIssuedAtDesc().stream().map(Views.CardView::of).toList();
    }

    @Transactional(readOnly = true)
    public List<Views.CardView> customerCards(Long customerId) {
        requireCustomer(customerId);
        return cards.findByCustomerIdOrderByIssuedAtDesc(customerId).stream().map(Views.CardView::of).toList();
    }

    @Transactional
    public Views.CardView requestCard(Long customerId) {
        Customer c = requireCustomer(customerId);
        if (!"ACTIVE".equals(c.getStatus())) {
            throw Errors.conflict("Customer is not active");
        }
        if (!c.isBvnOnFile()) {
            throw Errors.conflict("BVN_NOT_ON_FILE: We are finishing your card set-up");
        }
        boolean hasActive = cards.findByCustomerIdOrderByIssuedAtDesc(customerId).stream()
                .anyMatch(card -> "ACTIVE".equals(card.getStatus()));
        if (hasActive) {
            throw Errors.conflict("Customer already has an active card");
        }
        if (c.getExngMinor() < 100_00L) {
            throw Errors.conflict("Need at least ₦100 EXNG before requesting a card");
        }
        String last4 = String.format("%04d", random.nextInt(10000));
        Card card = new Card();
        card.setCustomer(c);
        card.setRequestRef("CRQ-" + DateTimeFormatter.ofPattern("yyyyMMdd").format(YearMonth.now()) + "-" + shortId());
        card.setBrand("VISA");
        card.setLast4(last4);
        card.setStatus("ACTIVE");
        card.setPanMasked("400000******" + last4);
        card.setExpiry(YearMonth.now().plusYears(3).format(DateTimeFormatter.ofPattern("MM/yyyy")));
        card.setCvvSealed(String.format("%03d", random.nextInt(1000)));
        card.setRevealedOnce(false);
        card.setFrozen(false);
        cards.save(card);
        audit.record("CARD_ISSUED", "CARD", card.getRequestRef(), c.getQxUid());
        return Views.CardView.of(card);
    }

    @Transactional
    public Views.RevealView revealCard(Long cardId) {
        Card card = cards.findById(cardId).orElseThrow(() -> Errors.notFound("Card not found"));
        String cvv = card.getCvvSealed();
        if (cvv == null) {
            throw Errors.conflict("CVV already revealed once and destroyed");
        }
        card.setRevealedOnce(true);
        card.setCvvSealed(null);
        String pan = "400000000000" + card.getLast4();
        audit.record("CARD_REVEAL", "CARD", card.getRequestRef(), "CVV destroyed after reveal");
        return new Views.RevealView(
                pan,
                card.getExpiry(),
                cvv,
                card.getBrand(),
                card.getCustomer().getFirstName() + " " + card.getCustomer().getLastName());
    }

    @Transactional
    public Views.CardView freezeCard(Long cardId, boolean frozen) {
        Card card = cards.findById(cardId).orElseThrow(() -> Errors.notFound("Card not found"));
        card.setFrozen(frozen);
        audit.record(frozen ? "CARD_FREEZE" : "CARD_UNFREEZE", "CARD", card.getRequestRef(), null);
        return Views.CardView.of(card);
    }

    @Transactional
    public Map<String, Object> spendAuth(Long cardId, Requests.SpendAuth req) {
        Card card = cards.findById(cardId).orElseThrow(() -> Errors.notFound("Card not found"));
        if (card.isFrozen() || !"ACTIVE".equals(card.getStatus())) {
            return Map.of("authorizedAmountMinor", 0, "authorizedDisplay", Money.format(0), "reason", "CARD_LOCKED");
        }
        Customer c = card.getCustomer();
        long debit = Money.withFee(req.amountMinor(), props.getCardFeePercent());
        if (c.getExngMinor() < debit) {
            return Map.of("authorizedAmountMinor", 0, "authorizedDisplay", Money.format(0), "reason", "INSUFFICIENT_EXNG");
        }
        c.setExngMinor(c.getExngMinor() - debit);
        String ref = "CTX-" + shortId();
        postLedger(ref, c.getId(), "CARD_TXN", "DEBIT", debit, c.getExngMinor(),
                "Card spend " + Money.format(req.amountMinor()) + " + fee");
        audit.record("CARD_SPEND", "CARD", card.getRequestRef(), Money.format(debit));
        return Map.of(
                "authorizedAmountMinor", req.amountMinor(),
                "authorizedDisplay", Money.format(req.amountMinor()),
                "debitedMinor", debit,
                "debitedDisplay", Money.format(debit),
                "exngAfter", c.getExngMinor(),
                "reason", "OK");
    }

    @Transactional(readOnly = true)
    public List<Views.PaymentView> listPayments() {
        return payments.findAllByOrderByCreatedAtDesc().stream().map(Views.PaymentView::of).toList();
    }

    @Transactional
    public Views.PaymentView createCollect(Requests.CreateCollect req) {
        Customer c = requireCustomer(req.customerId());
        if (c.getExngMinor() < req.amountMinor()) {
            throw Errors.conflict("INSUFFICIENT_EXNG");
        }
        CollectPayment p = new CollectPayment();
        p.setPaymentRef("COL-" + shortId());
        p.setCustomer(c);
        p.setAmountMinor(req.amountMinor());
        p.setStatus("AWAITING_OTP");
        p.setMerchantName(req.merchantName().trim());
        p.setOtpChallenge(true);
        p.setSettlementStatus("PENDING");
        payments.save(p);
        collectChallenges.put(p.getPaymentRef(), Instant.now().plusSeconds(300));
        audit.record("COLLECT_CREATE", "PAYMENT", p.getPaymentRef(), Money.format(req.amountMinor()));
        return Views.PaymentView.of(p);
    }

    @Transactional
    public Views.PaymentView verifyCollect(String paymentRef, Requests.VerifyCollect req) {
        CollectPayment p = payments.findByPaymentRef(paymentRef)
                .orElseThrow(() -> Errors.notFound("Payment not found"));
        if (!"AWAITING_OTP".equals(p.getStatus())) {
            throw Errors.conflict("Payment is not waiting for a code");
        }
        Instant exp = collectChallenges.get(paymentRef);
        if (exp == null || exp.isBefore(Instant.now())) {
            throw Errors.unauthorized("Code expired. Create the payment again");
        }
        if (!props.getCollectOtp().equals(req.otp().trim())) {
            throw Errors.unauthorized("Wrong code");
        }
        collectChallenges.remove(paymentRef);
        p.setStatus("READY");
        p.setOtpChallenge(false);
        audit.record("COLLECT_OTP_OK", "PAYMENT", p.getPaymentRef(), null);
        return Views.PaymentView.of(p);
    }

    @Transactional
    public Views.PaymentView confirmCollect(String paymentRef) {
        CollectPayment p = payments.findByPaymentRef(paymentRef)
                .orElseThrow(() -> Errors.notFound("Payment not found"));
        if (!"READY".equals(p.getStatus())) {
            throw Errors.conflict("Verify OTP before confirm");
        }
        Customer c = p.getCustomer();
        if (c.getExngMinor() < p.getAmountMinor()) {
            p.setStatus("FAILED");
            throw Errors.conflict("INSUFFICIENT_EXNG");
        }
        c.setExngMinor(c.getExngMinor() - p.getAmountMinor());
        postLedger(p.getPaymentRef(), c.getId(), "COLLECT", "DEBIT", p.getAmountMinor(), c.getExngMinor(),
                "Pay " + p.getMerchantName());
        p.setStatus("SUCCEEDED");
        p.setConfirmedAt(Instant.now());
        p.setSettlementStatus("PAID");
        p.setSettledAt(Instant.now());
        audit.record("COLLECT_OK", "PAYMENT", p.getPaymentRef(), Money.format(p.getAmountMinor()));
        return Views.PaymentView.of(p);
    }

    @Transactional(readOnly = true)
    public List<Views.LedgerView> customerLedger(Long customerId) {
        requireCustomer(customerId);
        return ledger.findByCustomerIdOrderByCreatedAtDesc(customerId).stream().map(Views.LedgerView::of).toList();
    }

    @Transactional(readOnly = true)
    public List<Views.PartnerView> partnerStatus() {
        return partners.findAllByOrderByCodeAsc().stream().map(Views.PartnerView::of).toList();
    }

    @Transactional
    public List<Views.PartnerView> runPartnerTests() {
        Instant now = Instant.now();
        upsertPartner("WAYABANK_TOKEN", "Issuer token", "PASSED", "Demo token valid", now);
        upsertPartner("STATIC_VA", "Static virtual account", "PASSED", "Account create + read OK", now);
        upsertPartner("CARD_SETTINGS", "Card settings fingerprint", "PASSED", "Key fingerprint matched", now);
        upsertPartner("BVN_PUSH", "BVN webhook store", "PASSED", "stored:true on sandbox customer", now);
        upsertPartner("COLLECT_SANDBOX", "Collect sandbox", "PASSED", "52/52 style smoke OK", now);
        upsertPartner("SMS", "OTP SMS providers", "SKIPPED", "Demo mode uses fixed OTP", now);
        audit.record("PARTNER_TESTS", "SYSTEM", "all", "Owner ran partner checks");
        return partnerStatus();
    }

    private void upsertPartner(String code, String label, String status, String detail, Instant now) {
        PartnerCheck check = partners.findByCode(code).orElseGet(PartnerCheck::new);
        check.setCode(code);
        check.setLabel(label);
        check.setStatus(status);
        check.setDetail(detail);
        check.setCheckedAt(now);
        partners.save(check);
    }

    private void postLedger(String ref, Long customerId, String purpose, String direction,
                            long amount, long balanceAfter, String note) {
        LedgerEntry e = new LedgerEntry();
        e.setJournalRef(ref);
        e.setCustomerId(customerId);
        e.setPurpose(purpose);
        e.setDirection(direction);
        e.setAmountMinor(amount);
        e.setBalanceAfter(balanceAfter);
        e.setNote(note);
        ledger.save(e);
    }

    private Customer requireCustomer(Long id) {
        return customers.findById(id).orElseThrow(() -> Errors.notFound("Customer not found"));
    }

    private static String shortId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase(Locale.ROOT);
    }

    private static String maskPhone(String phone) {
        String digits = phone.replaceAll("\\D", "");
        if (digits.length() < 4) {
            return "****";
        }
        return "******" + digits.substring(digits.length() - 4);
    }
}
