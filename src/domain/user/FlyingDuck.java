package domain.user;

public class FlyingDuck extends Duck implements Flyer{
    public FlyingDuck(Long id, String username, String email, String password,
                      DuckType type, double speed, double resistance){
        super(id, username, email, password, type, speed, resistance);
    }

    @Override
    public void fly(){
        System.out.println("Zbor");
    }

    @Override
    public String toString(){
        return "Flying Duck " + super.toString();
    }
}
