package interview.river.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * @author River
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.storage")
public class StorageConfigProperties {

    private String endpoint;
    private String accessKey;
    private String secretKey;
    private String bucket;
    private String region = "us-east-1";
    private Duration apiCallTimeout = Duration.ofSeconds(60);
    private Duration apiCallAttemptTimeout = Duration.ofSeconds(20);
    private boolean autoCreateBucket = true;
}
