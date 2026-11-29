package entity;

import dataAccess.UserDataBase;
import entity.User;

public class NotLoggedInUser implements User{

  @Override
  public boolean isLoggedIn() {
    return false;
  }

  @Override
  public String getUsername() {
    return "Guest";
  }

}
