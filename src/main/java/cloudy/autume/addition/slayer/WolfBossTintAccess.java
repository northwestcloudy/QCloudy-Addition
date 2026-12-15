package cloudy.autume.addition.slayer;

public interface WolfBossTintAccess {
    default void qcloudy$setBossTint(boolean value) {
        qcloudy$setBossTint(value, false, 0);
    }

    void qcloudy$setBossTint(boolean value, boolean host, long p2Token);

    boolean qcloudy$isHost();

    boolean qcloudy$hasBossTint();

    long qcloudy$p2Token();
}
