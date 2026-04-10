package cinema.model;

/**
 * Represents a system user (Customer or Admin).
 * Author: Radhe Kumar Mandal | ID: 2541151
 */
public class User {
    private int    userId;
    private String username;
    private String email;
    private String password;
    private String role;       // "customer" | "admin"

    public User() {}

    public User(int userId, String username, String email, String password, String role) {
        this.userId   = userId;
        this.username = username;
        this.email    = email;
        this.password = password;
        this.role     = role;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int    getUserId()   { return userId;   }
    public String getUsername() { return username; }
    public String getEmail()    { return email;    }
    public String getPassword() { return password; }
    public String getRole()     { return role;     }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setUserId(int userId)      { this.userId   = userId;   }
    public void setUsername(String u)      { this.username = u;        }
    public void setEmail(String e)         { this.email    = e;        }
    public void setPassword(String p)      { this.password = p;        }
    public void setRole(String r)          { this.role     = r;        }

    public boolean isAdmin() { return "admin".equalsIgnoreCase(role); }

    @Override public String toString() { return username + " (" + role + ")"; }
}
