package domain.user;

public abstract class Duck extends User{
    private DuckType type;
    private double speed;
    private double resistance;

    public Duck(Long id, String username, String email, String password,
                DuckType type, double speed, double resistance) {
        super(id, username, email, password);
        this.type = type;
        this.speed = speed;
        this.resistance = resistance;
    }

    @Override
    public String toString() {
        return "{ " + super.toString() +
                "type=" + type +
                ", speed=" + speed +
                ", resistance=" + resistance +
                " }";
    }

    public DuckType getType() {
        return type;
    }

    public void setType(DuckType type) {
        this.type = type;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public double getResistance() {
        return resistance;
    }

    public void setResistance(double resistance) {
        this.resistance = resistance;
    }
}
