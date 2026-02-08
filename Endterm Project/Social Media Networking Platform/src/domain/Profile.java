package domain;

import java.util.Arrays;

public class Profile {

    private String username;
    private SocialEntity[] content = new SocialEntity[20];
    private int contentCount = 0;

    public Profile(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    // Generics
    public <T extends SocialEntity> void addContent(T s) {
        if (contentCount < content.length) {
            content[contentCount++] = s;
        }
    }

    // Lambda
    public void showOwnContent() {
        System.out.println("Профиль: " + username);
        Arrays.stream(content, 0, contentCount)
                .forEach(item -> item.show());
        System.out.println();
    }
}
