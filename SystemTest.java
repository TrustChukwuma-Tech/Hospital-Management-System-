package test;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import model.Patient;
import service.Hospital;

/** Runs the project's test cases on a temporary folder, so real data is not touched. */
public class SystemTest {
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        File folder = Files.createTempDirectory("hms-test").toFile();
        Hospital h = new Hospital(folder.getPath());
        String day = LocalDate.now().plusDays(1).toString();

        Patient p = h.patients.register("Mercy Johnson", "Female", "1995-04-12", "08012345678", "Port Harcourt");
        pass("Register a valid patient", p.getPersonId().equals("PAT001"));
        rejects("Missing details", () -> h.patients.register("", "Female", "1995-04-12", "08012345678", "Lagos"));
        rejects("Duplicate ID", () -> h.patients.add(
                new Patient("PAT001", "John Okafor", "Male", "1990-08-25", "08098765432", "Lagos")));
        pass("Search existing patient", h.patients.get("PAT001").getFullName().equals("Mercy Johnson"));
        rejects("Search nonexistent patient", () -> h.patients.get("PAT999"));

        h.staff.addDoctor("Ada Obi", "08011111111", "General", "500000", "Family medicine");
        h.appointments.book("PAT001", "DOC001", day, "10:00");
        pass("Book appointment", h.appointments.all().size() == 1);
        rejects("Book for nonexistent patient", () -> h.appointments.book("PAT999", "DOC001", day, "11:00"));
        h.patients.register("John Okafor", "Male", "1990-08-25", "08098765432", "Lagos");
        rejects("Double-booking a doctor", () -> h.appointments.book("PAT002", "DOC001", day, "10:00"));

        Hospital restarted = new Hospital(folder.getPath());
        pass("Records survive restart", restarted.patients.all().size() == 2
                && restarted.appointments.all().size() == 1);

        h.billing.createBill("PAT001", "Consultation", "5000");
        rejects("Overpayment", () -> h.billing.pay("BIL001", "6000", "Cash"));
        h.auth.createUser("admin", "correct-password", "ADMIN", "-");
        pass("Wrong password denied", h.auth.login("admin", "wrong-password") == null
                && h.auth.login("admin", "correct-password") != null);
        rejects("Delete patient with records", () -> h.patients.delete("PAT001"));
        rejects("Pipe character in a field",
                () -> h.patients.register("Bad|Name", "Male", "2000-01-01", "08000000000", "Abuja"));

        for (File f : folder.listFiles()) f.delete();
        folder.delete();
        System.out.println(failed == 0 ? "\nALL TESTS PASSED" : "\n" + failed + " TEST(S) FAILED");
        if (failed > 0) System.exit(1);
    }

    private static void pass(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (!ok) failed++;
    }

    private static void rejects(String name, Runnable action) {
        try {
            action.run();
            pass(name, false);
        } catch (IllegalArgumentException e) {
            pass(name, true);
        }
    }
}
