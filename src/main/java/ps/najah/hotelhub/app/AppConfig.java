package ps.najah.hotelhub.app;

import ps.najah.hotelhub.exception.HotelException;
import ps.najah.hotelhub.model.PaymentProvider;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

/** Settings read from hotelhub.properties (payment provider, room file, report folder, credentials). */
public final class AppConfig {
    private final Properties properties;

    private AppConfig(Properties properties) {
        this.properties = properties;
    }

    /** Loads the file if it exists; missing keys fall back to defaults. */
    public static AppConfig load(Path file) {
        Properties properties = new Properties();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                properties.load(reader);
            } catch (IOException e) {
                throw new HotelException("Cannot read configuration " + file + ": " + e.getMessage(), e);
            }
        }
        return new AppConfig(properties);
    }

    public AppConfig withPaymentProvider(PaymentProvider provider) {
        Properties copy = new Properties();
        copy.putAll(properties);
        copy.setProperty("payment.provider", provider.name());
        return new AppConfig(copy);
    }

    public PaymentProvider paymentProvider() {
        String value = properties.getProperty("payment.provider", "PAYFAST").trim().toUpperCase(Locale.ROOT);
        try {
            return PaymentProvider.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new HotelException("Unknown payment.provider \"" + value + "\" in configuration (use PAYFAST or GLOBALPAY).");
        }
    }

    public Path roomsFile() {
        return Path.of(properties.getProperty("rooms.file", "rooms.txt"));
    }

    public Path reportsDirectory() {
        return Path.of(properties.getProperty("reports.dir", "reports"));
    }

    public String currency() {
        return properties.getProperty("currency", "USD");
    }

    public String payFastMerchantKey() {
        return properties.getProperty("payfast.merchantKey", "demo-merchant-key");
    }

    public String globalPayApiToken() {
        return properties.getProperty("globalpay.apiToken", "demo-api-token");
    }
}
