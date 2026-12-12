package com.aerova.pilot;

/** Read-only profile information for the authenticated Pilot. */
public class PilotProfile {
    private final int userId;
    private final String username;
    private final String fullName;
    private final String licenseNumber;
    private final String phone;
    private final String email;

    public PilotProfile(int userId, String username, String fullName,
                        String licenseNumber, String phone, String email) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.licenseNumber = licenseNumber;
        this.phone = phone;
        this.email = email;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getLicenseNumber() { return licenseNumber; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
}
