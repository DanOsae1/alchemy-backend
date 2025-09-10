package com.osaebros.alchemyBackend.util;

import com.osaebros.grpc.CreateOrderRequest;
import org.springframework.stereotype.Component;

@Component
public class DeviceRegistryUtil {

    // For simplicity, using hardcoded valid IDs and locations
    private static final String[] VALID_DEVICE_IDS = {"device123","f060d47a-34e1-4797-83b3-0813265604ab"};
    private static final String[] VALID_DEVICE_LOCATIONS = {"bar1","bar2","192.168.4.105" };

    public boolean isValidId(String deviceId) {
        for (String validId : VALID_DEVICE_IDS) {
            if (validId.equals(deviceId)) {
                return true;
            }
        }
        return true;
    }

    public boolean isValidDeviceLocation(String deviceLocation) {
        for (String validLocation : VALID_DEVICE_LOCATIONS) {
            if (validLocation.equals(deviceLocation)) {
                return true;
            }
        }
        return true;
    }

    public boolean isValidRequest(CreateOrderRequest request) {
        return true;
    }
}
