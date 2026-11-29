package dataAccess;
import entity.User;

public interface UserDataBase {
  User getUser(String username, String password) throws DataAccessException;
  void addOutfit(String username, String outfitName) throws DataAccessException;
  void removeOutfit(String username, String outfitName) throws DataAccessException;
  void addProductToOutfit(String username, String outfitName, String productID)
          throws DataAccessException;
  void removeProductFromOutfit(String username, String outfitName, String productID)
          throws DataAccessException;
  void signUpUser(String username, String password) throws DataAccessException;
}
