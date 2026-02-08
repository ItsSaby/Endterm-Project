package factory;

import domain.Post;
import domain.Story;
import domain.SocialEntity;

public class SocialEntityFactory {

    public static SocialEntity create(String type, String text, String author) {

        if (type.equalsIgnoreCase("post")) {
            return new Post.Builder()
                    .author(author)
                    .text(text)
                    .build();
        }

        if (type.equalsIgnoreCase("story")) {
            return new Story(text, author);
        }

        throw new IllegalArgumentException("Unknown social entity type");
    }
}
