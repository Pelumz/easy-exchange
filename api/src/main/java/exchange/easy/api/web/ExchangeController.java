package exchange.easy.api.web;

import exchange.easy.api.service.ExchangeService;
import exchange.easy.api.service.Requests;
import exchange.easy.api.service.Views;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ExchangeController {
    private final ExchangeService exchange;

    public ExchangeController(ExchangeService exchange) {
        this.exchange = exchange;
    }

    @GetMapping("/dashboard")
    Views.Dashboard dashboard() {
        return exchange.dashboard();
    }

    @GetMapping("/backing")
    Views.BackingView backing() {
        return exchange.backing();
    }

    @GetMapping("/customers")
    List<Views.CustomerView> customers() {
        return exchange.listCustomers();
    }

    @GetMapping("/customers/{id}")
    Views.CustomerView customer(@PathVariable Long id) {
        return exchange.getCustomer(id);
    }

    @PostMapping("/customers")
    Views.CustomerView create(@Valid @RequestBody Requests.NewCustomer body) {
        return exchange.createCustomer(body);
    }

    @PostMapping("/customers/{id}/fund")
    Views.CustomerView fund(@PathVariable Long id, @Valid @RequestBody Requests.FundExng body) {
        return exchange.fundExng(id, body);
    }

    @GetMapping("/customers/{id}/ledger")
    List<Views.LedgerView> ledger(@PathVariable Long id) {
        return exchange.customerLedger(id);
    }

    @GetMapping("/customers/{id}/cards")
    List<Views.CardView> customerCards(@PathVariable Long id) {
        return exchange.customerCards(id);
    }

    @PostMapping("/customers/{id}/cards")
    Views.CardView requestCard(@PathVariable Long id) {
        return exchange.requestCard(id);
    }

    @GetMapping("/cards")
    List<Views.CardView> cards() {
        return exchange.listCards();
    }

    @PostMapping("/cards/{id}/reveal")
    Views.RevealView reveal(@PathVariable Long id) {
        return exchange.revealCard(id);
    }

    @PostMapping("/cards/{id}/freeze")
    Views.CardView freeze(@PathVariable Long id, @RequestParam(defaultValue = "true") boolean frozen) {
        return exchange.freezeCard(id, frozen);
    }

    @PostMapping("/cards/{id}/spend-auth")
    Map<String, Object> spend(@PathVariable Long id, @Valid @RequestBody Requests.SpendAuth body) {
        return exchange.spendAuth(id, body);
    }

    @GetMapping("/collect/payments")
    List<Views.PaymentView> payments() {
        return exchange.listPayments();
    }

    @PostMapping("/collect/payments")
    Views.PaymentView createCollect(@Valid @RequestBody Requests.CreateCollect body) {
        return exchange.createCollect(body);
    }

    @PostMapping("/collect/payments/{ref}/verify-otp")
    Views.PaymentView verify(@PathVariable String ref, @Valid @RequestBody Requests.VerifyCollect body) {
        return exchange.verifyCollect(ref, body);
    }

    @PostMapping("/collect/payments/{ref}/confirm")
    Views.PaymentView confirm(@PathVariable String ref) {
        return exchange.confirmCollect(ref);
    }

    @GetMapping("/partners")
    List<Views.PartnerView> partners() {
        return exchange.partnerStatus();
    }

    @PostMapping("/partners/run")
    List<Views.PartnerView> runPartners() {
        return exchange.runPartnerTests();
    }
}
