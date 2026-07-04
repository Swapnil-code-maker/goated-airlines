package com.goatedairlines.app;

import com.goatedairlines.enums.Gender;
import com.goatedairlines.enums.PassengerType;
import com.goatedairlines.model.BookingPassenger;
import com.goatedairlines.model.Seat;
import com.goatedairlines.util.ConsoleInput;

import java.util.Scanner;

public class PassengerConsole {

    private final Seat selectedSeat;
    private final Scanner scanner;

    public PassengerConsole(Seat selectedSeat) {

        this.selectedSeat = selectedSeat;
        this.scanner = ConsoleInput.getScanner();

    }

    public BookingPassenger start() {

        while (true) {

            try {

                BookingPassenger passenger =
                        new BookingPassenger();

                passenger.setSeatId(
                        selectedSeat.getSeatId()
                );

                System.out.println();
                System.out.println("========================================");
                System.out.println("         PASSENGER DETAILS");
                System.out.println("========================================");

                System.out.print("Passenger Name : ");

                String name =
                        scanner.nextLine().trim();

                if (name.isBlank()) {

                    System.out.println(
                            "Passenger name cannot be empty."
                    );

                    continue;
                }

                passenger.setPassengerName(name);

                System.out.print("Age : ");

                int age =
                        Integer.parseInt(
                                scanner.nextLine()
                        );
                if (age <= 0 || age > 120) {

                    System.out.println(
                            "Please enter a valid age."
                    );

                    continue;
                }

                passenger.setAge(age);

                System.out.println();
                System.out.println("Select Gender");
                System.out.println("1. Male");
                System.out.println("2. Female");
                System.out.println("3. Other");
                System.out.print("Choice : ");

                String genderChoice =
                        scanner.nextLine();

                switch (genderChoice) {

                    case "1" ->
                            passenger.setGender(Gender.MALE);

                    case "2" ->
                            passenger.setGender(Gender.FEMALE);

                    case "3" ->
                            passenger.setGender(Gender.OTHER);

                    default -> {

                        System.out.println(
                                "Invalid gender selected."
                        );

                        continue;

                    }

                }

                System.out.println();
                System.out.println("Passenger Type");
                System.out.println("1. Adult");
                System.out.println("2. Child");
                System.out.println("3. Infant");
                System.out.print("Choice : ");

                String passengerTypeChoice =
                        scanner.nextLine();

                switch (passengerTypeChoice) {

                    case "1" ->
                            passenger.setPassengerType(
                                    PassengerType.ADULT
                            );

                    case "2" ->
                            passenger.setPassengerType(
                                    PassengerType.CHILD
                            );

                    case "3" ->
                            passenger.setPassengerType(
                                    PassengerType.INFANT
                            );

                    default -> {

                        System.out.println(
                                "Invalid passenger type."
                        );

                        continue;

                    }

                }

                System.out.println();
                System.out.println("========================================");
                System.out.println("      PASSENGER INFORMATION");
                System.out.println("========================================");
                System.out.println("Name           : " + passenger.getPassengerName());
                System.out.println("Age            : " + passenger.getAge());
                System.out.println("Gender         : " + passenger.getGender());
                System.out.println("Passenger Type : " + passenger.getPassengerType());
                System.out.println("Seat Number    : " + selectedSeat.getSeatNumber());
                System.out.println("========================================");

                System.out.println("1. Confirm");
                System.out.println("2. Re-enter Details");
                System.out.print("Choice : ");

                String confirmation =
                        scanner.nextLine();
                if ("1".equals(confirmation)) {

                    System.out.println();
                    System.out.println("========================================");
                    System.out.println("Passenger Details Confirmed");
                    System.out.println("========================================");

                    return passenger;

                }

                if ("2".equals(confirmation)) {

                    System.out.println();
                    System.out.println("Re-entering passenger details...");
                    continue;

                }

                System.out.println();
                System.out.println("Invalid choice. Please try again.");

            }
            catch (NumberFormatException exception) {

                System.out.println();
                System.out.println("Age must be a valid number.");

            }
            catch (IllegalArgumentException exception) {

                System.out.println();
                System.out.println(exception.getMessage());

            }
            catch (Exception exception) {

                System.out.println();
                System.out.println(
                        "Unable to capture passenger details."
                );

                System.out.println(
                        exception.getMessage()
                );

            }

        }

    }

}