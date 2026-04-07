package factory;

import domain.user.*;
import exceptions.UserFactoryException;
import repository.DbConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserFactory {

    public static User createUser(String type, Long id, String username, String email, String password, Object... params) {
        switch (type.toUpperCase()) {
            case "PERSON":
                String firstName = (String) params[0];
                String lastName = (String) params[1];
                String birthDate = (String) params[2];
                String occupation = (String) params[3];
                int empathyLevel = (Integer) params[4];
                return new Person(id, username, email, password, firstName, lastName, birthDate, occupation, empathyLevel);

            case "DUCK":
                DuckType duckType = (DuckType) params[0];
                double speed = (Double) params[1];
                double resistance = (Double) params[2];
                if (duckType == DuckType.SWIMMING){
                    return new SwimmingDuck(id, username, email, password, duckType, speed, resistance);
                }
                else if (duckType == DuckType.FLYING){
                    return  new FlyingDuck(id, username, email, password, duckType, speed, resistance);
                }
                else if (duckType == DuckType.FLYING_AND_SWIMMING){
                    return new FlyingAndSwimmingDuck(id, username, email, password, duckType, speed, resistance);
                }
            default:
                throw new UserFactoryException("Unknown user type: " + type);
        }
    }
}
