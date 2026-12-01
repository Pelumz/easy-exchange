package exchange.easy.api;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EasyExchangeApiApplication {
    public static void main(String[] args) {
        applyDatabaseUrl(System.getenv("DATABASE_URL"));
        SpringApplication.run(EasyExchangeApiApplication.class, args);
    }

    static void applyDatabaseUrl(String databaseUrl) {
        if (databaseUrl == null || databaseUrl.isBlank() || databaseUrl.startsWith("jdbc:")) {
            return;
        }
        URI uri = URI.create(databaseUrl.trim());
        String[] userInfo = uri.getRawUserInfo() == null ? new String[0] : uri.getRawUserInfo().split(":", 2);
        String port = uri.getPort() > 0 ? ":" + uri.getPort() : "";
        String query = uri.getRawQuery() == null ? "sslmode=require" : uri.getRawQuery();
        System.setProperty("spring.datasource.url",
                "jdbc:postgresql://" + uri.getHost() + port + uri.getRawPath() + "?" + query);
        if (userInfo.length > 0) {
            System.setProperty("spring.datasource.username", decode(userInfo[0]));
        }
        if (userInfo.length > 1) {
            System.setProperty("spring.datasource.password", decode(userInfo[1]));
        }
    }

    private static String decode(String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }
}
