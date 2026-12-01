package DataAccess;

import UseCases.Core.UserQuestionnaireData;
import java.sql.SQLException;
import java.util.Optional;

public interface UserInfoDataAccessInterface {
    void create(UserQuestionnaireData questionnaireData) throws SQLException;

    void update(UserQuestionnaireData questionnaireData) throws SQLException;

    Optional<UserQuestionnaireData> findByUsername(String username) throws SQLException;
}
