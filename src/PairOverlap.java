public record PairOverlap(int empId1, int empId2, long totalDays) {
    public PairOverlap(int empId1, int empId2, long totalDays) {
        // Ensure canonical ordering (empId1 < empId2) for easy grouping/comparison
        if (empId1 < empId2) {
            this.empId1 = empId1;
            this.empId2 = empId2;
        } else {
            this.empId1 = empId2;
            this.empId2 = empId1;
        }
        this.totalDays = totalDays;
    }

    @Override
    public String toString() {
        return empId1 + ", " + empId2 + ", " + totalDays;
    }
}