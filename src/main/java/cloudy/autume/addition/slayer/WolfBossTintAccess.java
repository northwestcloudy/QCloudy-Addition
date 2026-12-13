package cloudy.autume.addition.slayer;

public interface WolfBossTintAccess {
    default void qcloudy$setBossTint(boolean value) {
        qcloudy$setBossTint(value, 0);
    }

    void qcloudy$setBossTint(boolean value, long p2Token);

    boolean qcloudy$hasBossTint();

    long qcloudy$p2Token();
}
