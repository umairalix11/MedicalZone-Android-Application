package com.example.medicalzone;

public class Doctor {
    private long id;
    private String email;
    private String passwordHash;
    private String salt;
    private String specialization;
    private String licenseNumber;
    private String name;
    private String phone;
    private int verificationStatus; // 0: Unverified, 1: Verified
    private int profileSetup;

    public Doctor() {}

    public Doctor(long id, String email, String specialization, String licenseNumber, String name, String phone, int verificationStatus, int profileSetup) {
        this.id = id;
        this.email = email;
        this.specialization = specialization;
        this.licenseNumber = licenseNumber;
        this.name = name;
        this.phone = phone;
        this.verificationStatus = verificationStatus;
        this.profileSetup = profileSetup;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public int getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(int verificationStatus) { this.verificationStatus = verificationStatus; }

    public int getProfileSetup() { return profileSetup; }
    public void setProfileSetup(int profileSetup) { this.profileSetup = profileSetup; }
}
