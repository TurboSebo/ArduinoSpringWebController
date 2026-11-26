package io.github.turbosebo.arduinospringwebcontroller.auth;


import jakarta.persistence.*;

@Entity
@Table(name = "user_accounts")
public class UserAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String username;
    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AuthenticationService.Role role;

    @Column(nullable = false) private boolean blocked = false;
    @Column(nullable = false) private boolean mustChangePassword = false;

    protected UserAccount() { //required by JPA
    }

    public UserAccount(String username, String password, AuthenticationService.Role role) {
        this(username, password, role, false);
    }

    public UserAccount(String username, String password, AuthenticationService.Role role, boolean mustChangePassword) {
        this.username = username;
        this.passwordHash = password;
        this.role = role;
        this.mustChangePassword = mustChangePassword;
        this.blocked = false;
    }

    public AuthenticationService.Account toAccount() {
        return new AuthenticationService.Account(id, username, role, blocked, mustChangePassword);
    }

    public Long getId() {
        return id;
    }
    public String getUsername() {return username;}
    public String getPasswordHash() {return passwordHash;}
    public void setPasswordHash(String passwordHash) {this.passwordHash = passwordHash;}
    public AuthenticationService.Role getRole() {return role;}
    public boolean isBlocked() {return blocked;}
    public void setBlocked(boolean blocked) {this.blocked = blocked;}
    public boolean isMustChangePassword() {return mustChangePassword;}
    public void setMustChangePassword(boolean mustChangePassword) {this.mustChangePassword = mustChangePassword;}
    public void setUsername(String username) {this.username = username;}


}
