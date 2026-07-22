package enums;

public enum EducationLevel {
    OSNOVNA(1.0),
    SREDNJA(1.5),
    VISA(2.0),
    VISOKA(2.5),
    MASTER(3.0),
    DOKTORAT(3.5);

    private final double coefficient;

    EducationLevel(double coefficient) {
        this.coefficient = coefficient;
    }

    public double getCoefficient() {
        return coefficient;
    }
}
