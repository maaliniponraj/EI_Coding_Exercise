package com.smarthome.hub;

import com.smarthome.devices.SmartDevice;
import com.smarthome.exception.DeviceNotFoundException;
import com.smarthome.exception.InvalidActionException;
import com.smarthome.proxy.DeviceProxy;
import com.smarthome.util.LoggerUtil;

import java.util.*;

public class SmartHomeHub {
    private List<SmartDevice> devices = new ArrayList<>();
    private List<Trigger> triggers = new ArrayList<>();
    private Scheduler scheduler = new Scheduler();
    private boolean evaluatingTriggers = false;

    

    public void addDevice(SmartDevice device) {
        devices.add(device);
        LoggerUtil.log("Device added: " + device.getStatus());
        System.out.println("Device added: " + device.getStatus());
    }

    public void removeDevice(int id) throws DeviceNotFoundException {
        boolean removed = devices.removeIf(d -> d.getId() == id);
        if (!removed) throw new DeviceNotFoundException("Device " + id + " not found for removal.");
        LoggerUtil.log("Device " + id + " removed.");
        System.out.println("Device " + id + " removed.");
    }

    public void controlDevice(int id, String action) throws DeviceNotFoundException, InvalidActionException {
        for (SmartDevice d : devices) {
            if (d.getId() == id) {
                if (action.equalsIgnoreCase("on")) d.turnOn();
                else if (action.equalsIgnoreCase("off")) d.turnOff();
                else throw new InvalidActionException("Invalid action: " + action);
                LoggerUtil.log("Action applied: " + d.getStatus());
                checkTriggers();
                return;
            }
        }
        throw new DeviceNotFoundException("Device " + id + " not found.");
    }

    public void showStatus() {
        if (devices.isEmpty()) {
            System.out.println("No devices added yet.");
            return;
        }
        for (SmartDevice d : devices) {
            System.out.println(d.getStatus());
        }
    }

    public void addTrigger(Trigger trigger) {
        triggers.add(trigger);
        LoggerUtil.log("Trigger added: " + trigger.getDescription());
        System.out.println("Trigger added: " + trigger.getDescription());
    }


    private void checkTriggers() {
    if (evaluatingTriggers) return;
    evaluatingTriggers = true;

    Set<Integer> actedDevices = new HashSet<>();

    for (int i = triggers.size() - 1; i >= 0; i--) {
        Trigger t = triggers.get(i);
        if (!actedDevices.contains(t.getDeviceId())) {
            if (t.evaluate(devices, this)) {
                actedDevices.add(t.getDeviceId());
            }
        }
    }

    evaluatingTriggers = false;
}




    public void scheduleDeviceAction(int id, String time, String action) {
        try {
            scheduler.addTask(id, time, action);
        } catch (Exception e) {
            System.out.println("Scheduling Error: " + e.getMessage());
        }
    }

    public void runScheduledTasks() {
    scheduler.checkAndRunTasks(this);
    }

    public void updateThermostatTemp(int id, int newTemp) throws DeviceNotFoundException {
    for (SmartDevice d : devices) {
        SmartDevice actual = (d instanceof DeviceProxy) ? ((DeviceProxy) d).getRealDevice() : d;

        if (actual instanceof com.smarthome.devices.Thermostat && actual.getId() == id) {
            ((com.smarthome.devices.Thermostat) actual).setTemperature(newTemp);
            LoggerUtil.log("Thermostat " + id + " updated to " + newTemp + "°C");
            System.out.println("Thermostat " + id + " updated to " + newTemp + "°C");
            checkTriggers();
            return;
        }
    }
    throw new DeviceNotFoundException("Thermostat " + id + " not found.");
    }



    public void showScheduledTasks() {
        List<Scheduler.ScheduledTask> scheduledTasks = scheduler.getScheduledTasks();
        if (scheduledTasks.isEmpty()) {
            System.out.println("No scheduled tasks.");
        } else {
            System.out.println("Scheduled Tasks:");
            for (Scheduler.ScheduledTask task : scheduledTasks) {
                System.out.println(task);
            }
        }
    }

    public void showTriggers() {
        if (triggers.isEmpty()) {
            System.out.println("No triggers added.");
        } else {
            System.out.println("Automation Triggers:");
            for (Trigger t : triggers) {
                System.out.println(t.getDescription());
            }
        }
    }
}
