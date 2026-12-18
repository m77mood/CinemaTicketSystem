package model;
import java.io.Serializable;

public abstract class User implements Serializable{
    private static final long serialVersionUID = 1L;
    private int userId;
    private String username;
    private String password;
    private String email;
    private boolean loggedIn;

    public User(int userId, String username, String password, String email){
        this.userId = userId;
        this.username = (username == null) ? "" : username.trim();
        this.password = (password == null) ? "" : password;
        this.email = (email == null) ? "" : email.trim();
        this.loggedIn = false;
    }

    public boolean login(){
        if(this.username.trim().isEmpty() || this.password.isEmpty()){
            return false;
        }
        this.loggedIn = true;
        return true;
    }

    public boolean login(String inputUsername, String inputPassword){
        if (inputUsername == null || inputPassword == null) {
            return false;
        }
        if(this.username.equals(inputUsername.trim()) && this.password.equals(inputPassword)){
            this.loggedIn = true;
            return true;
        }
        return false;
    }

    public void logout(){
        this.loggedIn = false;
    }

    public void updateProfile(){
        if (this.username != null) {
            this.username = this.username.trim();
        }
        if (this.email != null) {
            this.email = this.email.trim();
        }
    }

    public void updateProfile(String username, String password, String email){
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (email == null || !isValidEmail(email.trim())) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        this.username = username.trim();
        this.password = password;
        this.email = email.trim();
        updateProfile();
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    public abstract String getRole();

    public int getUserId() {
        return userId;
    }
    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = (username == null) ? "" : username.trim();
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = (email == null) ? "" : email.trim();
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    @Override
    public String toString() {
        return "User{id=" + userId +
                ", username='" + username + "\'" +
                ", email='" + email + "\'" +
                ", role='" + getRole() + "\'" +
                ", loggedIn=" + loggedIn + "}";
    }
}
