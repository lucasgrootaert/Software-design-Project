package be.uantwerpen.sd.project.model;

public class Traveller {

    private String name;
    private String contactInfo;
    private int age;
    private String nationality;
    private String passportNumber;

    public Traveller(String name, String contactInfo, int age, String nationality, String passportNumber) {
        this.name = name;
        this.contactInfo = contactInfo;
        this.age = age;
        this.nationality = nationality;
        this.passportNumber = passportNumber;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getContactInfo() {
        return contactInfo;
    }
    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public int getAge() {
        return age;
    }
    public void setAge(int age) {
        this.age = age;
    }

    public String getNationality() {
        return nationality;
    }
    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getPassportNumber() {
        return passportNumber;
    }
    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }

}
