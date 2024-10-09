package model;

public class User {
	private static User instance;
	private String username;
	private String password;
	private String firstname;
	private String lastname;

	// Private constructor to prevent instantiation
	private User() {}

	// Public method to get the singleton instance
	public static User getInstance() {
		if (instance == null) {
			instance = new User();
		}
		return instance;
	}

	// Method to initialize or update user data
	public void setUserData(String username, String password, String firstname, String lastname) {
		this.username = username;
		this.password = password;
		this.firstname = firstname;
		this.lastname = lastname;
	}

	// Existing getters
	public String getUsername() {
		return username;
	}

	public String getPassword() {
		return password;
	}

	public String getFirstname() {
		return firstname;
	}

	public String getLastname() {
		return lastname;
	}

	// Existing setters
	public void setUsername(String username) {
		this.username = username;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public void setFirstname(String firstname) {
		this.firstname = firstname;
	}

	public void setLastname(String lastname) {
		this.lastname = lastname;
	}
}