import java.util.LinkedList;

public class UserAuthentication {
    private LinkedList<User> users;

    public UserAuthentication() {
        users = new LinkedList<>();
        users.add(new User("Murtaza", "Murtaza123", "Murtaza Sajid"));
        users.add(new User("Hamza", "Hamza123", "Operator"));
        users.add(new User("Bilal", "Bilal123", "Operator"));
        users.add(new User("Obaid", "Obaid123", "Admin"));
    }

    public User authenticate(String username, String password) {
        for (User user : users) {
            if (user.getUsername().equals(username) &&
                    user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    public void addUser(User user) {
        users.add(user);
    }
}