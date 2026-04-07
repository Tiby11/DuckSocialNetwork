package domain.user;

public class FlyingAndSwimmingDuck extends Duck implements Flyer, Swimmer{
    public FlyingAndSwimmingDuck(Long id, String username, String email, String password,
                                 DuckType type, double speed, double resistance){
        super(id, username, email, password, type, speed, resistance);
    }

    @Override
    public void fly() {
        System.out.println("Zbor");
    }

    @Override
    public void swim() {
        System.out.println("Inot");
    }

    @Override
    public String toString(){
        return "Flying and Swimming Duck " + super.toString();
    }
}
