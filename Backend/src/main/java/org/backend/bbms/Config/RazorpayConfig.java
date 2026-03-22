package org.backend.bbms.Config;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Razorpay Payment Gateway Configuration
 * Configures Razorpay client for payment processing
 */
@Configuration
@Slf4j
public class RazorpayConfig {

    @Value("${razorpay.key}")
    private String key;

    @Value("${razorpay.secret}")
    private String secret;

    /**
     * Create Razorpay client bean
     * @return RazorpayClient instance
     * @throws RazorpayException if configuration is invalid
     */
    @Bean
    public RazorpayClient razorpayClient() throws RazorpayException {
        log.info("Initializing Razorpay client with key: {}", key.substring(0, Math.min(10, key.length())) + "...");
        return new RazorpayClient(key, secret);
    }
}
