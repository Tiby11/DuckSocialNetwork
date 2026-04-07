package validator;

import domain.user.User;
import exceptions.ValidationException;

import java.util.Objects;

public class UserValidator implements ValidationStrategy{
    private String errorMessage;

    public UserValidator(){
        this.errorMessage = "";
    }

    @Override
    public void validate(User user){
        if (user.getUsername() == null){
            this.errorMessage += "Invalide username!\n";
        }
        if(!(user.getEmail().contains("@"))){
            this.errorMessage += "Invalide email!\n";
        }
        if(user.getPassword() == null){
            this.errorMessage += "Invalide password!";
        }
        if(!Objects.equals(this.errorMessage, "")){
            throw new ValidationException(this.errorMessage);
        }
    }
}
