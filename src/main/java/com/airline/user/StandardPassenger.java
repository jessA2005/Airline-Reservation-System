package com.airline.user;

public class StandardPassenger extends Passenger {

    public StandardPassenger(
            String name,
            String email,
            String password,
            String passportNumber,
            String phoneNumber) {

        super(
                name,
                email,
                password,
                passportNumber,
                phoneNumber);

    }

    @Override
    public String displayInfo() {
        return
                "Standard Passenger" + this.getProfile() +
                "\nPassportNumber: " + passportNumber +
                "\nPhonenumber: " + phoneNumber;
    }
}
