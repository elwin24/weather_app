package com.example.weathersdk.examples;

import com.example.weathersdk.dto.WeatherResponse;
import com.example.weathersdk.sdk.WeatherMode;
import com.example.weathersdk.sdk.WeatherSdk;
import com.example.weathersdk.sdk.WeatherSdkException;
import com.example.weathersdk.sdk.WeatherSdkFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Example demonstrating the WeatherSdkFactory usage.
 * Shows how to manage multiple SDK instances with different API keys.
 */
@Component
public class FactoryUsageExample implements CommandLineRunner {

    @Autowired
    private WeatherSdkFactory sdkFactory;

    @Override
    public void run(String... args) {
        System.out.println("=== Weather SDK Factory Usage Example ===\n");

        // Example 1: Creating SDK instances with different API keys
        example1_MultipleApiKeys();

        // Example 2: Preventing duplicate instances
        example2_PreventDuplicates();

        // Example 3: Managing SDK instances
        example3_ManagingInstances();

        // Example 4: Cleanup
        example4_Cleanup();
    }

    private void example1_MultipleApiKeys() {
        System.out.println("Example 1: Multiple API Keys");
        System.out.println("----------------------------");

        String apiKey1 = "api-key-1";
        String apiKey2 = "api-key-2";

        // Create SDK instances for different API keys
        WeatherSdk sdk1 = sdkFactory.getOrCreate(apiKey1, WeatherMode.ON_DEMAND);
        WeatherSdk sdk2 = sdkFactory.getOrCreate(apiKey2, WeatherMode.POLLING);

        System.out.println("Created SDK instances:");
        System.out.println("  SDK 1 (API Key 1): " + sdk1);
        System.out.println("  SDK 2 (API Key 2): " + sdk2);
        System.out.println("  Total instances: " + sdkFactory.size());

        System.out.println();
    }

    private void example2_PreventDuplicates() {
        System.out.println("Example 2: Preventing Duplicate Instances");
        System.out.println("-----------------------------------------");

        String apiKey = "same-api-key";

        // Create first instance
        WeatherSdk sdk1 = sdkFactory.getOrCreate(apiKey, WeatherMode.ON_DEMAND);
        System.out.println("Created first SDK instance: " + sdk1);

        // Try to create another instance with the same API key
        WeatherSdk sdk2 = sdkFactory.getOrCreate(apiKey, WeatherMode.ON_DEMAND);
        System.out.println("Requested second SDK instance: " + sdk2);

        // Both references point to the same instance
        System.out.println("Are they the same instance? " + (sdk1 == sdk2));
        System.out.println("Total instances: " + sdkFactory.size() + " (should be 1)");

        System.out.println();
    }

    private void example3_ManagingInstances() {
        System.out.println("Example 3: Managing SDK Instances");
        System.out.println("---------------------------------");

        String apiKey = "managed-api-key";

        // Check if instance exists
        System.out.println("Instance exists? " + sdkFactory.exists(apiKey));

        // Create instance
        WeatherSdk sdk = sdkFactory.getOrCreate(apiKey, WeatherMode.ON_DEMAND);
        System.out.println("Created instance. Exists? " + sdkFactory.exists(apiKey));

        // Get existing instance
        WeatherSdk retrieved = sdkFactory.get(apiKey);
        System.out.println("Retrieved instance: " + retrieved);
        System.out.println("Same instance? " + (sdk == retrieved));

        // Try to get non-existent instance
        WeatherSdk nonExistent = sdkFactory.get("non-existent-key");
        System.out.println("Non-existent instance: " + nonExistent);

        System.out.println();
    }

    private void example4_Cleanup() {
        System.out.println("Example 4: Cleanup");
        System.out.println("------------------");

        String apiKey1 = "cleanup-key-1";
        String apiKey2 = "cleanup-key-2";

        // Create multiple instances
        sdkFactory.getOrCreate(apiKey1, WeatherMode.ON_DEMAND);
        sdkFactory.getOrCreate(apiKey2, WeatherMode.POLLING);

        System.out.println("Created instances: " + sdkFactory.size());

        // Delete one instance
        boolean deleted = sdkFactory.delete(apiKey1);
        System.out.println("Deleted instance 1? " + deleted);
        System.out.println("Remaining instances: " + sdkFactory.size());
        System.out.println("Instance 1 exists? " + sdkFactory.exists(apiKey1));
        System.out.println("Instance 2 exists? " + sdkFactory.exists(apiKey2));

        // Shutdown all instances
        sdkFactory.shutdownAll();
        System.out.println("\nShutdown all instances. Remaining: " + sdkFactory.size());

        System.out.println();
    }
}

