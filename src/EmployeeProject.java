import java.time.LocalDate;

public record EmployeeProject(int empId, int projectId, LocalDate dateFrom, LocalDate dateTo) {
    @Override
    public String toString() {
        return "EmployeeProject{" +
                "empId=" + empId +
                ", projectId=" + projectId +
                ", dateFrom=" + dateFrom +
                ", dateTo=" + dateTo +
                '}';
    }
}