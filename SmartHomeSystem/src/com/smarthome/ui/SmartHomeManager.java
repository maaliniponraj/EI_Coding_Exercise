package com.smarthome.ui;

import com.smarthome.devices.SmartDevice;
import com.smarthome.exception.*;
import com.smarthome.factory.DeviceFactory;
import com.smarthome.hub.SmartHomeHub;
import com.smarthome.hub.Trigger;
import com.smarthome.proxy.DeviceProxy;

import java.util.InputMismatchException;
import java.util.Scanner;

public class SmartHomeManager {
    private final Scanner sc = new Scanner(System.in);
    private final SmartHomeHub hub = new SmartHomeHub();

    public void start() {
        boolean running = true;
        System.out.println("=== Smart Home System ===");

        while (running) {
            try {
                hub.runScheduledTasks();
                printMenu();

                int choice = getIntInput("Enter choice: ");

               switch (choice) {
                    case 1:
                        addDevice();
                        break;
                    case 2:
                        removeDevice();
                        break;
                    case 3:
                        controlDevice();
                        break;
                    case 4:
                        scheduleDeviceAction();
                        break;
                    case 5:
                        addTrigger();
                        break;
                    case 6:
                        updateThermostat();
                        break;
                    case 7:
                        hub.showStatus();
                        break;
                    case 8:
                        hub.showScheduledTasks();
                        break;
                    case 9:
                        hub.showTriggers();
                        break;
                    case 10:
                        System.out.println("Exiting...");
                        running = false;
                        break;
                    default:
                        throw new InvalidInputException("Invalid menu choice: " + choice);
                }

            } catch (InvalidInputException | DeviceNotFoundException | InvalidActionException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (InputMismatchException e) {
                System.out.println("Error: Please enter numbers where required.");
                sc.nextLine(); // clear buffer
            } catch (Exception e) {
                System.out.println("Unexpected Error: " + e.getMessage());
            }
        }

        sc.close();
        System.out.println("Goodbye!");
    }

    private void printMenu() {
        System.out.println("\n--- Smart Home Menu ---");
        System.out.println("1. Add Device");
        System.out.println("2. Remove Device");
        System.out.println("3. Turn Device On/Off");
        System.out.println("4. Schedule Device Action");
        System.out.println("5. Add Automation Trigger");
        System.out.println("6. Update Thermostat Temperature");
        System.out.println("7. Show Device Status");
        System.out.println("8. Show Scheduled Tasks");
        System.out.println("9. Show Automation Triggers");
        System.out.println("10. Exit");
    }

    private void addDevice() throws InvalidInputException {
        System.out.print("Enter device type (light/thermostat/door): ");
        String type = sc.next();
        System.out.print("Enter device ID: ");
        int id = sc.nextInt();
        SmartDevice device = DeviceFactory.createDevice(type, id);
        hub.addDevice(new DeviceProxy(device));
    }

    private void removeDevice() throws DeviceNotFoundException {
        int id = getIntInput("Enter device ID to remove: ");
        hub.removeDevice(id);
    }

    private void controlDevice() throws DeviceNotFoundException, InvalidActionException {
        int id = getIntInput("Enter device ID: ");
        System.out.print("Enter action (on/off): ");
        String action = sc.next();
        hub.controlDevice(id, action);
    }

    private void scheduleDeviceAction() {
        int id = getIntInput("Enter device ID: ");
        System.out.print("Enter time (HH:MM): ");
        String time = sc.next();
        System.out.print("Enter action (on/off): ");
        String action = sc.next();
        hub.scheduleDeviceAction(id, time, action);
    }

    private void addTrigger() throws InvalidInputException {
        int threshold = getIntInput("Enter thermostat threshold: ");
        int targetId = getIntInput("Enter target device ID: ");
        System.out.print("Enter action (on/off): ");
        String action = sc.next();
        Trigger trigger = new Trigger("If temp > " + threshold + " then " + action + " device " + targetId,
                threshold, targetId, action);
        hub.addTrigger(trigger);
    }

    private void updateThermostat() throws DeviceNotFoundException {
        int id = getIntInput("Enter thermostat ID: ");
        int temp = getIntInput("Enter new temperature: ");
        hub.updateThermostatTemp(id, temp);
    }

    private int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!sc.hasNextInt()) {
            System.out.println("Invalid input. Please enter a number.");
            sc.nextLine();
            System.out.print(prompt);
        }
        return sc.nextInt();
    }
}
