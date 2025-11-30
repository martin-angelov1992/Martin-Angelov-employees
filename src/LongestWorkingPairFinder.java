import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LongestWorkingPairFinder {

    private static final LocalDate TODAY = LocalDate.now();
    private static final List<DateTimeFormatter> DATE_FORMATTERS = Arrays.asList(
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("MM-dd-yyyy")
    );

    private static LocalDate parseDate(String dateString) {
        if (dateString == null || dateString.trim().equalsIgnoreCase("NULL")) {
            return TODAY;
        }
        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                return LocalDate.parse(dateString.trim(), formatter);
            } catch (DateTimeParseException ignored) {}
        }
        throw new DateTimeParseException("Could not parse date: " + dateString + " with any supported format.", dateString, 0);
    }

    public List<EmployeeProject> loadData(String filePath) {
        List<EmployeeProject> projects = new ArrayList<>();
        Path path = Paths.get(filePath);

        try (BufferedReader br = new BufferedReader(new FileReader(path.toFile()))) {
            String line;
            br.readLine(); // Skip header
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                if (values.length != 4) {
                    System.err.println("Skipping malformed line: " + line);
                    continue;
                }

                try {
                    int empId = Integer.parseInt(values[0].trim());
                    int projectId = Integer.parseInt(values[1].trim());
                    LocalDate dateFrom = parseDate(values[2].trim());
                    LocalDate dateTo = parseDate(values[3].trim());

                    if (dateFrom.isAfter(dateTo)) {
                        System.err.println("Warning: Invalid date range for EmpID " + empId + " on ProjectID " + projectId + ". Skipping.");
                        continue;
                    }
                    projects.add(new EmployeeProject(empId, projectId, dateFrom, dateTo));
                } catch (Exception e) {
                    System.err.println("Skipping line due to parsing error (" + e.getClass().getSimpleName() + "): " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
        return projects;
    }

    private long calculateOverlapDays(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {
        LocalDate overlapStart = start1.isAfter(start2) ? start1 : start2;
        LocalDate overlapEnd = end1.isBefore(end2) ? end1 : end2;

        // Check if the overlap period is valid (start must be on or before end)
        if (!overlapStart.isAfter(overlapEnd)) {
            // Use ChronoUnit.DAYS.between(start, end) and add 1 for inclusive range.
            return ChronoUnit.DAYS.between(overlapStart, overlapEnd) + 1;
        }

        return 0;
    }

    public PairOverlap findLongestWorkingPair(List<EmployeeProject> projects) {

        Map<Integer, List<EmployeeProject>> projectsByProject = projects.stream()
                .collect(Collectors.groupingBy(EmployeeProject::projectId));

        Map<EmployeePair, Long> pairTotalOverlapDays = new HashMap<>();

        for (List<EmployeeProject> employeesOnProject : projectsByProject.values()) {
            for (int i = 0; i < employeesOnProject.size(); i++) {
                for (int j = i + 1; j < employeesOnProject.size(); j++) {

                    EmployeeProject p1 = employeesOnProject.get(i);
                    EmployeeProject p2 = employeesOnProject.get(j);

                    if (p1.empId() == p2.empId()) continue;

                    long overlapDays = calculateOverlapDays(
                            p1.dateFrom(), p1.dateTo(),
                            p2.dateFrom(), p2.dateTo()
                    );

                    if (overlapDays > 0) {
                        EmployeePair pair = new EmployeePair(p1.empId(), p2.empId());

                        // Aggregate the overlap days
                        pairTotalOverlapDays.merge(pair, overlapDays, Long::sum);
                    }
                }
            }
        }

        return pairTotalOverlapDays.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> new PairOverlap(
                        entry.getKey().getId1(),
                        entry.getKey().getId2(),
                        entry.getValue()
                ))
                .orElse(new PairOverlap(0, 0, 0));
    }


    /**
     * Main method to demonstrate the solution, accepting the file path via command line arguments.
     * @param args The first argument (args[0]) is expected to be the path to the CSV file.
     */
    static void main(String[] args) {
        // --- COMMAND LINE HANDLING ---
        if (args.length == 0) {
            System.err.println("Error: Please provide the path to the CSV file as a command line argument.");
            System.err.println("Usage: java LongestWorkingPairFinder <path/to/input.csv>");
            return;
        }

        String filePath = args[0];

        LongestWorkingPairFinder finder = new LongestWorkingPairFinder();

        // 1. Load data
        List<EmployeeProject> projects = finder.loadData(filePath);

        if (projects.isEmpty()) {
            System.out.println("No valid data was loaded or file was not found.");
            return;
        }

        // 2. Find the longest working pair
        PairOverlap result = finder.findLongestWorkingPair(projects);

        // 3. Output the result
        System.out.println(result);
    }
}