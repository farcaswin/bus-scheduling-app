package agency.model;

public class OfficePerson extends Entity<Integer>{
    private String username;
    private String password;

    public OfficePerson(Integer integer, String username, String password) {
        super(integer);
        this.username = username;
        this.password = password;
    }

    public OfficePerson() {
        super(0);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "OfficePerson{" +
                "username='" + username + '\'' +
                ", password='" + password + '\'' +
                '}';
    }
}