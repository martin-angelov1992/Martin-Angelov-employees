import java.util.Objects;

public class EmployeePair {
    private final int id1;
    private final int id2;

    public EmployeePair(int empId1, int empId2) {
        // Enforce canonical order internally
        if (empId1 < empId2) {
            this.id1 = empId1;
            this.id2 = empId2;
        } else {
            this.id1 = empId2;
            this.id2 = empId1;
        }
    }

    public int getId1() { return id1; }
    public int getId2() { return id2; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmployeePair that = (EmployeePair) o;
        // Due to canonical ordering in the constructor, simple comparison works
        return id1 == that.id1 && id2 == that.id2;
    }

    @Override
    public int hashCode() {
        // Due to canonical ordering, hash code only depends on the ordered (id1, id2)
        return Objects.hash(id1, id2);
    }
}