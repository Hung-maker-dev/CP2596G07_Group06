import java.util.ArrayList;
import java.util.List;

/** Bài 1 - Nguyễn Minh Duy */
public class StudentManager {
    record Student(String code, String fullName) { }

    private final List<Student> students = new ArrayList<>();

    void add(String code, String fullName) { students.add(new Student(code, fullName)); }

    boolean remove(String code) { return students.removeIf(s -> s.code().equals(code)); }

    public static void main(String[] args) {
        StudentManager manager = new StudentManager();
        manager.add("SV01", "An");
        manager.add("SV02", "Binh");
        manager.remove("SV01");
        manager.students.forEach(System.out::println);
    }
}
