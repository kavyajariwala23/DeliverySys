package abstractclass;

import interfaces.User;

public abstract class Account implements User {
    protected String username;
    protected String password;
    protected boolean isVerified;

    public Account(String username, String password) {
        this.username = username;
        this.password = password;
        this.isVerified = false;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void verifyAccount() {
        this.isVerified = true;
    }
}


