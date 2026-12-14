package Admin;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class UserStore {

    private static final Map<String, String> USERS = new HashMap<>();

    static {
        loadFromFile();
    }

    public static void addUser(String userId, String password) {
        USERS.put(userId, password);
    }

    public static boolean isValidLogin(String userId, String password) {
        if (!USERS.containsKey(userId)) {
            loadFromFile();
        }
        String savedPassword = USERS.get(userId);
        return savedPassword != null && savedPassword.equals(password);
    }

    public static void loadFromFile() {
        File file = new File("Registrations.txt");
        if (!file.exists()) {
            return;
        }
        String currentUser = null;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith("User ID: ")) {
                    currentUser = trimmed.substring("User ID: ".length()).trim();
                } else if (trimmed.startsWith("Password: ") && currentUser != null) {
                    USERS.putIfAbsent(currentUser, trimmed.substring("Password: ".length()).trim());
                } else if (trimmed.startsWith("====")) {
                    currentUser = null;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
