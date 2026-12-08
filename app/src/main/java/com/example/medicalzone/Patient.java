package com.example.medicalzone;

public class Patient {
    private long id;
    private String email;
    private String passwordHash;
    private String salt;
    private String name;
    private String phone;
    private String age;
    private String gender;
    private int profileSetup;

    public Patient() {}

    public Patient(long id, String email, String name, String phone, String age, String gender, int profileSetup) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.phone = phone;
        this.age = age;
        this.gender = gender;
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

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAge() { return age; }
    public void setAge(String age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public int getProfileSetup() { return profileSetup; }
    public void setProfileSetup(int profileSetup) { this.profileSetup = profileSetup; }
}
