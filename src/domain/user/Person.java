package domain.user;

public class Person extends User{
    private String firstName;
    private String lastName;
    private String birthDate;
    private String occupation;
    private int empathyLevel;

    public Person(Long id, String username, String email, String password,
                  String firstName, String lastName, String birthDate,
                  String occupation, int empathyLevel){
        super(id, username, email, password);
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.occupation = occupation;
        this.empathyLevel = empathyLevel;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public int getEmpathyLevel() {
        return empathyLevel;
    }

    public void setEmpathyLevel(int empathyLevel) {
        this.empathyLevel = empathyLevel;
    }

    @Override
    public String toString() {
        return "Person{ " + super.toString() +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", birthDate='" + birthDate + '\'' +
                ", occupation='" + occupation + '\'' +
                ", empathyLevel=" + empathyLevel +
                " }";
    }
}
