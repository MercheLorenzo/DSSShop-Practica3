package es.ugr.dss.dssshop.data;

/**
 * Temporary administrator credentials, never serialized or logged.
 */
public final class AdminSession {
    private static String username, authorization;

    private AdminSession() {
    }

    public static String username() {
        return username;
    }

    public static String authorization() {
        return authorization;
    }

    public static void open(String user, String auth) {
        username = user;
        authorization = auth;
    }

    public static void clear() {
        username = null;
        authorization = null;
    }
}
