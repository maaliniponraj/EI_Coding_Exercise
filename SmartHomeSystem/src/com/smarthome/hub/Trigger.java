package com.smarthome.hub;

import com.smarthome.devices.SmartDevice;
import com.smarthome.devices.Thermostat;
import com.smarthome.exception.InvalidInputException;
import com.smarthome.proxy.DeviceProxy;

import java.util.List;

public class Trigger {
    private String description;
    private int threshold;
    private int deviceId;
    private String action;

    public Trigger(String description, int threshold, int deviceId, String action) throws InvalidInputException {
        if (threshold < 0) {
            throw new InvalidInputException("Thermostat threshold cannot be negative.");
        }
        if (!(action.equalsIgnoreCase("on") || action.equalsIgnoreCase("off"))) {
            throw new InvalidInputException("Invalid action for trigger: " + action);
        }
        this.description = description;
        this.threshold = threshold;
        this.deviceId = deviceId;
        this.action = action;
    }

    public String getDescription() {
        return description;
    }

    public int getThreshold() {
        return threshold;
    }

    public int getDeviceId() {
        return deviceId;
    }

    public String getAction() {
        return action;
    }

    public boolean evaluate(List<SmartDevice> devices, SmartHomeHub hub) {
        for (SmartDevice d : devices) {
            SmartDevice actual = (d instanceof DeviceProxy)
                    ? ((DeviceProxy) d).getRealDevice()
                    : d;

            if (actual instanceof Thermostat) {
                Thermostat t = (Thermostat) actual;

                if (t.getTemperature() > threshold) {
                    try {
                        hub.controlDevice(deviceId, action);
                        return true; 
                    } catch (Exception e) {
                        System.out.println("Trigger failed: " + e.getMessage());
                    }
                }
            }
        }
        return false; 
    }
}
