package data_access;

import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

/**
 * Everything the account use cases (signup, login, logout) need from storage, in one type.
 * Both the file storage and the Supabase storage implement this, so AppBuilder can pick either one.
 */
public interface UserDataAccess extends SignupUserDataAccessInterface,
        LoginUserDataAccessInterface, LogoutUserDataAccessInterface {
}
