import java.time.LocalDate;

class Person {
    String name;
    String surname;
    LocalDate birthDate;

    public Person(String name, String surname, LocalDate birthDate) {
        this.name = name;
        this.surname = surname;
        this.birthDate = birthDate;
    }
}