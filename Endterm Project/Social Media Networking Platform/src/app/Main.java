package app;

import factory.SocialEntityFactory;
import repository.ProfileDAO;
import repository.ProfileRepository;
import domain.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class Main {

    public static void main(String[] args) throws Exception {

        // DIP: зависимость от интерфейса
        ProfileRepository dao = new ProfileDAO();

        BufferedReader reader =
                new BufferedReader(new InputStreamReader(System.in));

        SocialNetwork sn = new SocialNetwork("QuraqKorpe");

        Profile alice = new Profile("Мансур");
        Profile bob = new Profile("Диас");

        sn.addUser(alice);
        sn.addUser(bob);

        // FACTORY PATTERN (начальные данные)
        SocialEntity p1 =
                SocialEntityFactory.create(
                        "post",
                        "Иоу как дела?",
                        "Мансур"
                );

        SocialEntity p2 =
                SocialEntityFactory.create(
                        "post",
                        "Как бы понять эту Джаву??",
                        "Мансур"
                );

        SocialEntity p3 =
                SocialEntityFactory.create(
                        "post",
                        "Чтм Диас глянь на нож который я купил",
                        "Диас"
                );

        alice.addContent(p1);
        alice.addContent(p2);
        bob.addContent(p3);

        boolean run = true;

        while (run) {
            System.out.println("=== Главное меню ===");
            System.out.println("1. Показать все публикации");
            System.out.println("2. Добавить новый пост");
            System.out.println("3. Добавить сторис");
            System.out.println("4. Показать профиль");
            System.out.println("5. Выход");
            System.out.println("6. Админ панель");
            System.out.print("Выберите пункт: ");

            String input = reader.readLine();
            if (input == null || input.isEmpty()) continue;

            int choice = Integer.parseInt(input);

            switch (choice) {

                case 1:
                    sn.showAllContent();
                    break;

                case 2: {
                    System.out.print("Введите ваше имя пользователя: ");
                    String user = reader.readLine();
                    Profile prof = sn.findUserByName(user);

                    if (prof == null) {
                        System.out.println("Такого пользователя не существует\n");
                        break;
                    }

                    System.out.print("Введите текст поста: ");
                    String text = reader.readLine();

                    // BUILDER PATTERN
                    Post post = new Post.Builder()
                            .author(prof.getUsername())
                            .text(text)
                            .build();

                    prof.addContent(post);
                    System.out.println("Пост успешно создан\n");
                    break;
                }

                case 3: {
                    System.out.print("Введите ваше имя пользователя: ");
                    String userS = reader.readLine();
                    Profile profS = sn.findUserByName(userS);

                    if (profS == null) {
                        System.out.println("Такого пользователя не существует\n");
                        break;
                    }

                    System.out.print("Введите текст сториса: ");
                    String storyText = reader.readLine();

                    // FACTORY PATTERN
                    SocialEntity story =
                            SocialEntityFactory.create(
                                    "story",
                                    storyText,
                                    profS.getUsername()
                            );

                    profS.addContent(story);
                    System.out.println("Сторис успешно добавлен\n");
                    break;
                }

                case 4: {
                    System.out.print("Введите имя пользователя: ");
                    String user2 = reader.readLine();
                    Profile prof2 = sn.findUserByName(user2);

                    if (prof2 != null) {
                        prof2.showOwnContent();
                    } else {
                        System.out.println("Такого пользователя не существует\n");
                    }
                    break;
                }

                case 5:
                    run = false;
                    System.out.println("Выход...");
                    break;

                case 6: {
                    boolean adminRun = true;

                    while (adminRun) {
                        System.out.println("\n=== Админ панель ===");
                        System.out.println("1. Добавить профиль (DB)");
                        System.out.println("2. Показать все профили (DB)");
                        System.out.println("3. Удалить профиль (DB)");
                        System.out.println("4. Обновить данные профиля (DB)");
                        System.out.println("0. Назад");
                        System.out.print("Выберите пункт: ");

                        String adminInput = reader.readLine();
                        if (adminInput == null || adminInput.isEmpty()) continue;

                        int adminChoice = Integer.parseInt(adminInput);

                        switch (adminChoice) {
                            case 1:
                                System.out.print("Введите username: ");
                                String username = reader.readLine();

                                System.out.print("Введите email: ");
                                String email = reader.readLine();

                                dao.addProfile(username, email);
                                System.out.println("Профиль добавлен в БД\n");
                                break;

                            case 2:
                                dao.getProfiles();
                                System.out.println();
                                break;

                            case 3:
                                System.out.print("Введите ID профиля для удаления: ");
                                int id = Integer.parseInt(reader.readLine());

                                dao.deleteProfile(id);
                                System.out.println("Профиль удалён из БД\n");
                                break;

                            case 4:
                                System.out.print("Введите ID профиля: ");
                                int updId = Integer.parseInt(reader.readLine());

                                System.out.print("Введите новый username: ");
                                String newUsername = reader.readLine();

                                System.out.print("Введите новый email: ");
                                String newEmail = reader.readLine();

                                dao.updateProfile(updId, newUsername, newEmail);
                                System.out.println("Профиль обновлён\n");
                                break;

                            case 0:
                                adminRun = false;
                                System.out.println("Возврат в главное меню\n");
                                break;

                            default:
                                System.out.println("Неверный выбор\n");
                        }
                    }
                    break;
                }

                default:
                    System.out.println("Неверный выбор\n");
            }
        }
    }
}
