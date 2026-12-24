package be.uantwerpen.sd.project.model;

// Model class with the personal details of a traveller.
public class Traveller {

    private String name;
    private String contactInfo;
    private int age;
    private String nationality;
    private String passportNumber;

    // Creates a traveller with all personal details.
    public Traveller(String name, String contactInfo, int age, String nationality, String passportNumber) {
        this.name = name;
        this.contactInfo = contactInfo;
        this.age = age;
        this.nationality = nationality;
        this.passportNumber = passportNumber;
    }

    // Returns the name.
    public String getName() {
        return name;
    }

    // Sets the name.
    public void setName(String name) {
        this.name = name;
    }

    // Returns the contact info.
    public String getContactInfo() {
        return contactInfo;
    }

    // Sets the contact info.
    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    // Returns the age.
    public int getAge() {
        return age;
    }

    // Sets the age.
    public void setAge(int age) {
        this.age = age;
    }

    // Returns the nationality.
    public String getNationality() {
        return nationality;
    }

    // Sets the nationality.
    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    // Returns the passport number.
    public String getPassportNumber() {
        return passportNumber;
    }

    // Sets the passport number.
    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }

}
