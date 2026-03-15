import java.io.BufferedWriter;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

class mergeParts {
    public void merge(int totalParts, DateTimeFormatter dtf) {
        try {
            Path filePath_ = Path.of("final_list.txt");
            if (Files.exists(filePath_)) Files.delete(filePath_);
            Files.createFile(filePath_);

            Map<Integer, Scanner> readers = new HashMap<>();
            PriorityQueue<PersonLine> pq = new PriorityQueue<>(Comparator.comparing(pl -> pl.person.birthDate));

            for (int i = 1; i <= totalParts; i++) {
                File file = new File("temp" + i + ".csv");
                if (file.exists()) {
                    Scanner reader = new Scanner(file);
                    if (reader.hasNextLine()) {
                        String line = reader.nextLine();
                        String[] parts = line.split(",");
                        String name = parts[0];
                        String surname = parts[1];
                        LocalDate birth = LocalDate.parse(parts[2], dtf);
                        pq.add(new PersonLine(new Person(name, surname, birth), i));
                        readers.put(i, reader);
                    }
                }
            }

            try (BufferedWriter bw = Files.newBufferedWriter(filePath_, StandardOpenOption.APPEND)) {
                while (!pq.isEmpty()) {
                    PersonLine minPL = pq.poll();

                    bw.write("Name: " + minPL.person.name + " Surname: " + minPL.person.surname + " Birthday: " + dtf.format(minPL.person.birthDate));
                    bw.newLine();

                    Scanner minReader = readers.get(minPL.fileIndex);
                    if (minReader.hasNextLine()) {
                        String line = minReader.nextLine();
                        String[] parts = line.split(",");
                        String name = parts[0];
                        String surname = parts[1];
                        LocalDate birth = LocalDate.parse(parts[2], dtf);
                        pq.add(new PersonLine(new Person(name, surname, birth), minPL.fileIndex));
                    } else {
                        minReader.close();
                        File fileToDelete = new File("temp" + minPL.fileIndex + ".csv");
                        if (fileToDelete.exists()) {
                            fileToDelete.delete();
                            System.out.println("Deleted merged chunk: " + fileToDelete.getName());
                        }
                    }
                }
            }

            System.out.println("Merge completed! Final sorted file: final_list.txt");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
