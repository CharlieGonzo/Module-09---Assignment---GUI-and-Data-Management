package service;

import java.util.prefs.Preferences;

/**
 * Thread-safe singleton holding the current logged-in user's session.
 * Uses double-checked locking with a volatile instance field.
 *
 * @author Charles Gonzalez Jr
 */
public class UserSession {

    private static volatile UserSession instance;

    private String userName;
    private String password;
    private String privileges;

    private UserSession(String userName, String password, String privileges) {
        this.userName = userName;
        this.password = password;
        this.privileges = privileges;
        Preferences userPreferences = Preferences.userRoot();
        userPreferences.put("USERNAME", userName);
        userPreferences.put("PASSWORD", password);
        userPreferences.put("PRIVILEGES", privileges);
    }

    public static UserSession getInstance(String userName, String password, String privileges) {
        if (instance == null) {
            synchronized (UserSession.class) {
                if (instance == null) {
                    instance = new UserSession(userName, password, privileges);
                }
            }
        }
        return instance;
    }

    public static UserSession getInstance(String userName, String password) {
        return getInstance(userName, password, "USER");
    }

    /** Returns the existing session or null if none is active. */
    public static UserSession getInstance() {
        return instance;
    }

    public synchronized String getUserName() {
        return this.userName;
    }

    public synchronized String getPassword() {
        return this.password;
    }

    public synchronized String getPrivileges() {
        return this.privileges;
    }

    /** Clears session fields and resets the singleton so a new session can be created. */
    public synchronized void cleanUserSession() {
        this.userName = "";
        this.password = "";
        this.privileges = "";
        instance = null;
    }

    /** Persists a new user account to the Preferences store for login validation. */
    public static void saveAccount(String email, String password) {
        Preferences prefs = Preferences.userRoot().node("accounts");
        prefs.put(email, password);
    }

    /** Returns true if the given email/password match a stored account. */
    public static boolean validateCredentials(String email, String password) {
        Preferences prefs = Preferences.userRoot().node("accounts");
        String stored = prefs.get(email, null);
        return stored != null && stored.equals(password);
    }

    @Override
    public String toString() {
        return "UserSession{userName='" + this.userName + "', privileges=" + this.privileges + '}';
    }
}
