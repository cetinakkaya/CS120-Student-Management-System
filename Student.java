public class Student {
    private final int id;
    private final String name;
    private final int score;

    public Student(int id, String name, int score) {
        this.id = id;
        this.name = name.trim();
        this.score = score;
        if (this.name.isEmpty() || this.name.contains(",")) {
            throw new IllegalArgumentException("Enter a name without commas.");
        }
    }

    public int getId() {
        return id;
    }

    public String toFileLine() {
        return id + "," + name + "," + score;
    }

    public static Student fromFileLine(String line) {
        String[] fields = line.split(",", -1);
        if (fields.length != 3) {
            throw new IllegalArgumentException("Expected ID,name,score.");
        }
        return new Student(Integer.parseInt(fields[0].trim()), fields[1],
                           Integer.parseInt(fields[2].trim()));
    }

    @Override
    public String toString() {
        return "ID " + id + " | " + name + " | Score " + score;
    }
}
