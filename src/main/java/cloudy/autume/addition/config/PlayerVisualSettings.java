package cloudy.autume.addition.config;

public final class PlayerVisualSettings {
    public boolean modelEnabled;
    public boolean ownPlayer = true;
    public boolean otherPlayers;
    public boolean scaleHeldItems = true;
    public boolean scaleArmor;
    public int headPercent = 100;
    public int bodyPercent = 45;

    public boolean viewEnabled;
    public boolean compactEmptyHand = true;
    public boolean hideEmptyHand;
    public boolean twoHandedMaps = true;
    public int emptyHandPercent = 82;
    public Hand main = new Hand();
    public Hand off = new Hand();

    enum Preset {
        CHIBI(100, 35), SMALL(65, 65);

        final int head;
        final int body;

        Preset(int head, int body) {
            this.head = head;
            this.body = body;
        }
    }

    void apply(Preset preset) {
        headPercent = preset.head;
        bodyPercent = preset.body;
    }

    // Each page owns only its secondary settings. Keep both master switches and key bindings.
    void resetProportions() {
        var defaults = new PlayerVisualSettings();
        ownPlayer = defaults.ownPlayer;
        otherPlayers = defaults.otherPlayers;
        scaleHeldItems = defaults.scaleHeldItems;
        scaleArmor = defaults.scaleArmor;
        headPercent = defaults.headPercent;
        bodyPercent = defaults.bodyPercent;
    }

    void resetFirstPerson() {
        var defaults = new PlayerVisualSettings();
        compactEmptyHand = defaults.compactEmptyHand;
        hideEmptyHand = defaults.hideEmptyHand;
        twoHandedMaps = defaults.twoHandedMaps;
        emptyHandPercent = defaults.emptyHandPercent;
        main = defaults.main;
        off = defaults.off;
    }

    public void normalize() {
        headPercent = Math.clamp(headPercent, 5, 100);
        bodyPercent = Math.clamp(bodyPercent, 5, 100);
        emptyHandPercent = Math.clamp(emptyHandPercent, 50, 100);
        if (main == null) main = new Hand();
        if (off == null) off = new Hand();
        main.normalize();
        off.normalize();
    }

    public static final class Hand {
        public int scalePercent = 100;
        public int x, y, z;
        public int pitch, yaw, roll;

        private void normalize() {
            scalePercent = Math.clamp(scalePercent, 1, 100);
            x = Math.clamp(x, -50, 50);
            y = Math.clamp(y, -50, 50);
            z = Math.clamp(z, -50, 50);
            pitch = Math.clamp(pitch, -45, 45);
            yaw = Math.clamp(yaw, -45, 45);
            roll = Math.clamp(roll, -45, 45);
        }
    }
}
