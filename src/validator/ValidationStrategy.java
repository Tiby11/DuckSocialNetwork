package validator;

import domain.user.User;

public interface ValidationStrategy {
    void validate(User user);
}
