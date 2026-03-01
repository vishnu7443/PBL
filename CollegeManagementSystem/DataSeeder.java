import com.college.model.*;
import com.college.service.*;
import com.college.config.DBConnection;
import java.sql.*;
import java.time.LocalDate;

public class DataSeeder {
    public static void main(String[] args) {
        System.out.println("Starting Data Seeding...");

        try {
            // 1. Ensure Departments exist and get their IDs
            int cseId = getDeptId("CSE");
            int eceId = getDeptId("ECE");

            if (cseId == -1 || eceId == -1) {
                System.out.println("Departments not found. Please run MasterRepair first.");
                return;
            }

            StudentService studentService = new StudentService();
            StaffService staffService = new StaffService();

            // 2. Add 10 Students
            System.out.println("Seeding Students...");
            for (int i = 1; i <= 10; i++) {
                Student s = new Student();
                s.setName("Student " + i);
                s.setEmail("student" + i + "@college.edu");
                s.setPhone("987654321" + (i % 10));
                s.setDob(LocalDate.of(2000 + (i % 5), 1 + (i % 12), 1 + (i % 28)));
                s.setDeptId(i <= 5 ? cseId : eceId);
                s.setAddress("Street " + i + ", College Campus");
                s.setGender(i % 2 == 0 ? "Male" : "Female");

                try {
                    studentService.addStudent(s, "std" + i, "pass" + i);
                    System.out.println("- Added Student: " + s.getName());
                } catch (Exception e) {
                    System.out.println("- Failed to add Student " + i + ": " + e.getMessage());
                }
            }

            // 3. Add 5 Staff
            System.out.println("\nSeeding Staff...");
            String[] subjects = { "Java", "Python", "Database", "Networking", "AI" };
            for (int i = 1; i <= 5; i++) {
                Staff st = new Staff();
                st.setName("Professor " + i);
                st.setEmail("prof" + i + "@college.edu");
                st.setPhone("887766554" + i);
                st.setDeptId(i <= 3 ? cseId : eceId);
                st.setSubject(subjects[i - 1]);
                st.setDesignation("Assistant Professor");

                try {
                    staffService.addStaff(st, "staff" + i, "pass" + i);
                    System.out.println("- Added Staff: " + st.getName());
                } catch (Exception e) {
                    System.out.println("- Failed to add Staff " + i + ": " + e.getMessage());
                }
            }

            System.out.println("\nDATA SEEDING COMPLETE!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static int getDeptId(String code) throws SQLException {
        try (Connection conn = DBConnection.getInstance().getConnection();
                PreparedStatement ps = conn.prepareStatement("SELECT DEPT_ID FROM DEPARTMENTS WHERE DEPT_CODE = ?")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1);
            }
        }
        return -1;
    }
}
