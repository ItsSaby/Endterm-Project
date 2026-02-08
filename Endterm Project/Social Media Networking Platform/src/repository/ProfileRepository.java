package repository;

public interface ProfileRepository {

    void addProfile(String username, String email);
    void getProfiles();
    void deleteProfile(int id);
    void updateProfile(int id, String newUsername, String newEmail);
}
