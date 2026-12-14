import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static final File FILE = new File("students.txt");

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        while (true) {
            System.out.println("\n1. Show all students");
            System.out.println("2. Add a student");
            System.out.println("3. Delete a student");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");
            if (!input.hasNextLine()) {
                break;
            }
            String choice = input.nextLine().trim();

            try {
                if (choice.equals("1")) {
                    showAllStudents();
                } else if (choice.equals("2")) {
                    addStudent(input);
                } else if (choice.equals("3")) {
                    deleteStudent(input);
                } else if (choice.equals("4")) {
                    break;
                } else {
                    System.out.println("Choose 1, 2, 3, or 4.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Enter a whole number for the ID and score.");
            } catch (IllegalArgumentException | IOException e) {
                System.out.println(e.getMessage());
            } catch (java.util.NoSuchElementException e) {
                break;
            }
        }
        input.close();
    }

    private static ArrayList<Student> loadStudents() throws IOException {
        ArrayList<Student> students = new ArrayList<>();
        if (!FILE.exists()) {
            return students;
        }

        try (Scanner reader = new Scanner(FILE, "UTF-8")) {
            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                try {
                    students.add(Student.fromFileLine(line));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Check students.txt, line " + (students.size() + 1));
                }
            }
            if (reader.ioException() != null) {
                throw reader.ioException();
            }
        }
        return students;
    }

    private static void showAllStudents() throws IOException {
        ArrayList<Student> students = loadStudents();
        if (students.isEmpty()) {
            System.out.println("No students yet.");
        }
        for (Student student : students) {
            System.out.println(student);
        }
    }

    private static void addStudent(Scanner input) throws IOException {
        ArrayList<Student> students = loadStudents();
        System.out.print("Student ID: ");
        int id = Integer.parseInt(input.nextLine().trim());
        for (Student student : students) {
            if (student.getId() == id) {
                System.out.println("That ID already exists.");
                return;
            }
        }

        System.out.print("Name: ");
        String name = input.nextLine();
        System.out.print("Score: ");
        int score = Integer.parseInt(input.nextLine().trim());
        Student student = new Student(id, name, score);

        String record = student.toFileLine() + System.lineSeparator();
        // A hand-edited file may be missing its last line break.
        if (!students.isEmpty()) {
            String text = Files.readString(FILE.toPath());
            if (!text.endsWith("\n") && !text.endsWith("\r")) {
                record = System.lineSeparator() + record;
            }
        }
        writeText(FILE, record, true);
        System.out.println("Student added.");
    }

    private static void deleteStudent(Scanner input) throws IOException {
        ArrayList<Student> students = loadStudents();
        System.out.print("ID to delete: ");
        int id = Integer.parseInt(input.nextLine().trim());

        String remaining = "";
        boolean found = false;
        for (Student student : students) {
            if (student.getId() == id) {
                found = true;
            } else {
                remaining += student.toFileLine() + System.lineSeparator();
            }
        }
        if (!found) {
            System.out.println("Student not found.");
            return;
        }

        // Replace the roster only after saving the remaining students.
        File temp = File.createTempFile("roster", ".txt", new File("."));
        try {
            writeText(temp, remaining, false);
            Files.move(temp.toPath(), FILE.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } finally {
            temp.delete();
        }
        System.out.println("Student deleted.");
    }

    private static void writeText(File file, String text, boolean append) throws IOException {
        FileOutputStream stream = new FileOutputStream(file, append);
        PrintWriter writer = new PrintWriter(stream, false, StandardCharsets.UTF_8);
        writer.print(text);
        writer.close();
        if (writer.checkError()) {
            throw new IOException("Could not save the student records.");
        }
    }
}
