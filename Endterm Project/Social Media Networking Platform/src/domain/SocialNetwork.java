package domain;

public class SocialNetwork {

    private String name;
    private Profile[] users = new Profile[20];
    private int userCount = 0;

    public SocialNetwork(String name) {
        this.name = name;
    }

    public void addUser(Profile p) {
        users[userCount++] = p;
    }

    public void showAllContent() {
        for (int i = 0; i < userCount; i++) {
            users[i].showOwnContent();
        }
    }

    public Profile findUserByName(String username) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equals(username)) {
                return users[i];
            }
        }
        return null;
    }
}
