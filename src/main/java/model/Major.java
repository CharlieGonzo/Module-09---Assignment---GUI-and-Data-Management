package model;

/**
 * Enumeration of available academic majors for student registration.
 *
 * @author Charles Gonzalez Jr
 */
public enum Major {
    CS,
    CPIS,
    English,
    Business,
    Mathematics,
    Science,
    Other;

    @Override
    public String toString() {
        return name();
    }
}
