package domain.user;

public class SwimmingDuck extends Duck implements Swimmer{
    public SwimmingDuck(Long id, String username, String email, String password,
                        DuckType type, double speed, double resistance){
        super(id, username, email, password, type, speed, resistance);
    }

    @Override
    public void swim(){
        System.out.println("Inot");
    }

    @Override
    public String toString(){
        return "Swimming Duck" + super.toString();
    }
}
