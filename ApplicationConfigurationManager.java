import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

class ConfigurationLoadException extends RuntimeException {

    public ConfigurationLoadException(String message) {
        super(message);
    }
}

public final class ApplicationConfigurationManager {

    private static volatile ApplicationConfigurationManager instance;

    private final Map<String, String> configurationValues;

    private int reloadCount;

    private ApplicationConfigurationManager() {
        this.configurationValues = new HashMap<>();
        loadDefaultConfiguration();
        this.reloadCount = 1;
    }

    public static ApplicationConfigurationManager getInstance() {

        ApplicationConfigurationManager localReference = instance;

        if (localReference == null) {

            synchronized (ApplicationConfigurationManager.class) {

                localReference = instance;

                if (localReference == null) {
                    instance = localReference =
                        new ApplicationConfigurationManager();
                }
            }
        }

        return localReference;
    }

    private void loadDefaultConfiguration() {

        configurationValues.put(
            "app.name",
            "OrderProcessingSystem"
        );

        configurationValues.put(
            "app.environment",
            "PRODUCTION"
        );

        configurationValues.put(
            "db.max.connections",
            "50"
        );

        configurationValues.put(
            "retry.max.attempts",
            "3"
        );

        configurationValues.put(
            "log.path",
            "/var/log/order-processing"
        );
    }

    public String getValue(String key) {

        String value = configurationValues.get(key);

        if (value == null) {
            throw new ConfigurationLoadException(
                "Configuration key not found: " + key
            );
        }

        return value;
    }

    public synchronized void setValue(
        String key,
        String value
    ) {

        configurationValues.put(key, value);
    }

    public synchronized void reload() {

        configurationValues.clear();
        loadDefaultConfiguration();
        reloadCount++;
    }

    public int getReloadCount() {

        return reloadCount;
    }

    public Map<String, String> getAllValues() {

        return Collections.unmodifiableMap(
            configurationValues
        );
    }
}