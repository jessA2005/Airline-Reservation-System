package com.airline.user;

public class Admin extends User {

    private String employeeId;

    public Admin(
            String name,
            String email,
            String password,
            String employeeId) {

        super(name, email, password);
        if (employeeId == null || employeeId.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid Employee ID.");
        }
        this.employeeId = employeeId.trim();
    }

    public String getEmployeeId() {
        return employeeId;
    }
}
