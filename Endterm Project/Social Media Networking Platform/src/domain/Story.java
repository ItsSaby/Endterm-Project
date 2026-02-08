package domain;

public class Story extends SocialEntity {

    private String text;

    public Story(String text, String author) {
        super(author);
        this.text = text;
    }

    @Override
    public void show() {
        System.out.println("STORY by " + author + ": " + text);
    }
}
