package exchange.easy.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "easy")
public class EasyProperties {
    private String jwtSecret;
    private long jwtTtlSeconds = 3600;
    private String demoOtp = "246810";
    private String collectOtp = "123456";
    private String corsOrigins = "http://localhost:5174";
    private boolean seedDemoData = true;
    private double cardFeePercent = 1.5;
    private long merchantNairaHeld = 19_000_000L;

    public String getJwtSecret() {
        return jwtSecret;
    }

    public void setJwtSecret(String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    public long getJwtTtlSeconds() {
        return jwtTtlSeconds;
    }

    public void setJwtTtlSeconds(long jwtTtlSeconds) {
        this.jwtTtlSeconds = jwtTtlSeconds;
    }

    public String getDemoOtp() {
        return demoOtp;
    }

    public void setDemoOtp(String demoOtp) {
        this.demoOtp = demoOtp;
    }

    public String getCollectOtp() {
        return collectOtp;
    }

    public void setCollectOtp(String collectOtp) {
        this.collectOtp = collectOtp;
    }

    public String getCorsOrigins() {
        return corsOrigins;
    }

    public void setCorsOrigins(String corsOrigins) {
        this.corsOrigins = corsOrigins;
    }

    public boolean isSeedDemoData() {
        return seedDemoData;
    }

    public void setSeedDemoData(boolean seedDemoData) {
        this.seedDemoData = seedDemoData;
    }

    public double getCardFeePercent() {
        return cardFeePercent;
    }

    public void setCardFeePercent(double cardFeePercent) {
        this.cardFeePercent = cardFeePercent;
    }

    public long getMerchantNairaHeld() {
        return merchantNairaHeld;
    }

    public void setMerchantNairaHeld(long merchantNairaHeld) {
        this.merchantNairaHeld = merchantNairaHeld;
    }
}
