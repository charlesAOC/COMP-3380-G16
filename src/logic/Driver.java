package logic;

public class Driver {

    private static int id;
    private static String firstName;
    private static String lastName;
    private static String ref;
    private static String dob;
    private static String nationality;
    private static int fastestPitStop;
    private static int first;
    private static int second;
    private static int third;

    ////////////////////////////////////////////////////////////////////
    /// GETTERS
    /// /////////////////////////////////////////////////////////////////
    public static int GetId() {
        return id;
    }

    public static String GetFirstName() {
        return firstName;
    }

    public static String GetLastName() {
        return lastName;
    }

    public static String GetRef() {
        return ref;
    }

    public static String GetDob() {
        return dob;
    }

    public static String GetNationality() {
        return nationality;
    }

    public static int GetFastestPitStop() {
        return fastestPitStop;
    }

    public static int GetFirst() {
        return first;
    }

    public static int GetSecond() {
        return second;
    }

    public static int GetThird() {
        return third;
    }

    ////////////////////////////////////////////////////////////////////
    /// SETTERS
    /// /////////////////////////////////////////////////////////////////

    public static void SetId(int id_) {
        id = id_;
    }

    public static void SetFirstName(String firstName_) {
        firstName = firstName_;
    }

    public static void SetLastName(String lastName_) {
        lastName = lastName_;
    }

    public static void SetRef(String ref_) {
        ref = ref_;
    }

    public static void SetDob(String dob_) {
        dob = dob_;
    }

    public static void SetNationality(String nationality_) {
        nationality = nationality_;
    }

    public static void SetFastestPitStop(int fastestPitStop_) {
        fastestPitStop = fastestPitStop_;
    }

    public static void SetFirst(int first_) {
        first = first_;
    }

    public static void SetSecond(int second_) {
        second = second_;
    }

    public static void SetThird(int third_) {
        third = third_;
    }

}
