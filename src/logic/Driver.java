package logic;

public class Driver {

    private static Integer id = null;
    private static String firstName = null;
    private static String lastName = null;
    private static String ref = null;
    private static String dob = null;
    private static String nationality = null;
    private static Integer fastestPitStop = null;
    private static Integer first = null;
    private static Integer second = null;
    private static Integer third = null;

    public static void DisplayDriverBio() {
        System.out.printf("""
                Driver Details
                --------------
                ID:                    %d
                First name:            %s
                Last name:             %s
                Ref:                   %s
                Date of birth:         %s
                Nationality:           %s
                Fastest pit stop:      %d
                First place finishes:  %d
                Second place finishes: %d
                Third place finishes:  %d
                """,
                id, firstName, lastName, ref, dob, nationality,
                fastestPitStop, first, second, third);

    }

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
