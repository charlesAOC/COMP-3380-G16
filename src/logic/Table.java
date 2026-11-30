package logic;

/**
 * TableName
 * Enum to hold table names. prevents hard coding
 */
public enum Table {

    // table names
    CONSTRUCTOR("constructor"),
    CIRCUIT("circuit"),
    STATUS("status"),
    DRIVER("driver"),
    RACE("race"),
    CONSTRUCTOR_RESULT("constructor_result"),
    CONSTRUCTOR_STANDING("constructor_standing"),
    DRIVER_STANDING("driver_standing"),
    LAP_TIME("lap_time"),
    PIT_STOP("pit_stop"),
    QUALIFYING("qualifying"),
    SPRINT_RESULT("sprint_result"),
    RESULT("result");

    // instance method for string
    private String name;

    // enum constructor
    Table(String name) {
        this.name = name;
    }

    // getter
    public String getName() {
        return this.name;
    }

    @Override
    public String toString() {
        return AccountHelper.GetUsername() + "." + name;
    }
}
