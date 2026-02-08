package domain;

public class Post extends SocialEntity {

    private String text;

    private Post(Builder builder) {
        super(builder.author);
        this.text = builder.text;
    }

    @Override
    public void show() {
        System.out.println("POST by " + author + ": " + text);
    }

    // Builder
    public static class Builder {
        private String author;
        private String text;

        public Builder author(String author) {
            this.author = author;
            return this;
        }

        public Builder text(String text) {
            this.text = text;
            return this;
        }

        public Post build() {
            return new Post(this);
        }
    }
}
