package exchange.easy.api.service;

import exchange.easy.api.domain.Card;
import exchange.easy.api.domain.CollectPayment;
import exchange.easy.api.domain.Customer;
import exchange.easy.api.domain.LedgerEntry;
import exchange.easy.api.domain.PartnerCheck;
import exchange.easy.api.domain.StaffUser;
import java.time.Instant;
import java.util.List;

public final class Views {
    private Views() {
    }

    public record StaffView(Long id, String email, String firstName, String lastName, String role) {
        public static StaffView of(StaffUser u) {
            return new StaffView(u.getId(), u.getEmail(), u.getFirstName(), u.getLastName(), u.getRole());
        }
    }

    public record CustomerView(
            Long id,
            String qxUid,
            String firstName,
            String lastName,
            String phone,
            String email,
            String status,
            boolean bvnOnFile,
            String bvnLast4,
            String bvnPhoneMasked,
            long exngMinor,
            String exngDisplay,
            Instant createdAt
    ) {
        public static CustomerView of(Customer c) {
            return new CustomerView(
                    c.getId(), c.getQxUid(), c.getFirstName(), c.getLastName(), c.getPhone(), c.getEmail(),
                    c.getStatus(), c.isBvnOnFile(), c.getBvnLast4(), c.getBvnPhoneMasked(),
                    c.getExngMinor(), Money.format(c.getExngMinor()), c.getCreatedAt());
        }
    }

    public record CardView(
            Long id,
            String requestRef,
            Long customerId,
            String customerName,
            String brand,
            String last4,
            String status,
            String panMasked,
            String expiry,
            boolean cvvAvailable,
            boolean frozen,
            Instant issuedAt
    ) {
        public static CardView of(Card card) {
            Customer c = card.getCustomer();
            return new CardView(
                    card.getId(),
                    card.getRequestRef(),
                    c.getId(),
                    c.getFirstName() + " " + c.getLastName(),
                    card.getBrand(),
                    card.getLast4(),
                    card.getStatus(),
                    card.getPanMasked(),
                    card.getExpiry(),
                    card.getCvvSealed() != null && !card.isRevealedOnce(),
                    card.isFrozen(),
                    card.getIssuedAt());
        }
    }

    public record RevealView(String pan, String expiry, String cvv, String brand, String holder) {
    }

    public record LedgerView(
            Long id, String journalRef, Long customerId, String purpose, String direction,
            long amountMinor, String amountDisplay, Long balanceAfter, String note, Instant createdAt
    ) {
        public static LedgerView of(LedgerEntry e) {
            return new LedgerView(
                    e.getId(), e.getJournalRef(), e.getCustomerId(), e.getPurpose(), e.getDirection(),
                    e.getAmountMinor(), Money.format(e.getAmountMinor()), e.getBalanceAfter(),
                    e.getNote(), e.getCreatedAt());
        }
    }

    public record PaymentView(
            Long id, String paymentRef, Long customerId, String customerName, long amountMinor,
            String amountDisplay, String status, String merchantName, boolean otpChallenge,
            String settlementStatus, Instant createdAt, Instant confirmedAt, Instant settledAt
    ) {
        public static PaymentView of(CollectPayment p) {
            Customer c = p.getCustomer();
            return new PaymentView(
                    p.getId(), p.getPaymentRef(), c.getId(), c.getFirstName() + " " + c.getLastName(),
                    p.getAmountMinor(), Money.format(p.getAmountMinor()), p.getStatus(), p.getMerchantName(),
                    p.isOtpChallenge(), p.getSettlementStatus(), p.getCreatedAt(), p.getConfirmedAt(), p.getSettledAt());
        }
    }

    public record PartnerView(String code, String label, String status, String detail, Instant checkedAt) {
        public static PartnerView of(PartnerCheck c) {
            return new PartnerView(c.getCode(), c.getLabel(), c.getStatus(), c.getDetail(), c.getCheckedAt());
        }
    }

    public record BackingView(
            long exngLiabilityMinor,
            String exngLiabilityDisplay,
            long nairaHeldMinor,
            String nairaHeldDisplay,
            long varianceMinor,
            String varianceDisplay,
            String status
    ) {
    }

    public record Dashboard(
            long customers,
            long activeCards,
            long openPayments,
            long collectVolumeMinor,
            String collectVolumeDisplay,
            long exngLiabilityMinor,
            String exngLiabilityDisplay,
            BackingView backing,
            List<PartnerView> partners,
            List<LedgerView> recentLedger
    ) {
    }
}
