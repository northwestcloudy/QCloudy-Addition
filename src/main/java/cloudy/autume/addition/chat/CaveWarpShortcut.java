package cloudy.autume.addition.chat;

public final class CaveWarpShortcut {
    private CaveWarpShortcut() {}

    // Fabric supplies the command without its slash. Replace it in place so only one command is sent.
    public static String rewrite(String command) {
        return "cave".equalsIgnoreCase(command) || "warp cave".equalsIgnoreCase(command)
                ? "warp restless_cave" : command;
    }
}
