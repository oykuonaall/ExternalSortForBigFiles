import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.Scanner;

public class ExternalSort {
    public static void main(String[] args) {
        try {
            Scanner scanner=new Scanner(System.in);

            System.out.println("Please enter the size of the temp files:");

            int maxRowInFile=scanner.nextInt();
            int i = 1;

            File myObj = new File("people.csv");
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            ArrayList<Person> filePart = new ArrayList<>();

            try (Scanner myReader = new Scanner(myObj)) {
                if (myReader.hasNextLine()) {
                    myReader.nextLine();
                }

                while (myReader.hasNextLine()) {
                    String line = myReader.nextLine();
                    if (!line.isEmpty()) {
                        String[] parts = line.split(",");
                        String name = parts[0];
                        String surname = parts[1];
                        LocalDate birth = LocalDate.parse(parts[2], dtf);

                        filePart.add(new Person(name, surname, birth));

                        if (filePart.size() >= maxRowInFile) {
                            Collections.sort(filePart, Comparator.comparing(p -> p.birthDate));

                            String fileName = "temp" + i + ".csv";
                            Path tempPath = Path.of(fileName);

                            if (Files.exists(tempPath)) {
                                Files.delete(tempPath);
                            }

                            try (BufferedWriter bw = Files.newBufferedWriter(tempPath, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                                for (Person p : filePart) {
                                    bw.write(p.name + "," + p.surname + "," + dtf.format(p.birthDate));
                                    bw.newLine();
                                }
                            }

                            System.out.println("Chunk created: " + tempPath.toAbsolutePath());
                            filePart.clear();
                            i++;
                        }
                    }
                }

                if (!filePart.isEmpty()) {
                    Collections.sort(filePart, Comparator.comparing(p -> p.birthDate));

                    String fileName = "temp" + i + ".csv";
                    Path tempPath = Path.of(fileName);

                    if (Files.exists(tempPath)) {
                        Files.delete(tempPath);
                    }

                    try (BufferedWriter bw = Files.newBufferedWriter(tempPath, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                        for (Person p : filePart) {
                            bw.write(p.name + "," + p.surname + "," + dtf.format(p.birthDate));
                            bw.newLine();
                        }
                    }

                    System.out.println("Last chunk created: " + tempPath.toAbsolutePath());
                }

                new mergeParts().merge(i , dtf);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}



