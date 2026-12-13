package cloudy.autume.addition.slayer;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Independent read-only fallback for the official Alpha host. Never grants command/network authority. */
final class WolfSlayerContext {
    private static final Pattern SKYBLOCK_TITLE = Pattern.compile("skyblock(?:alpha|coop|alphacoop|coopalpha)?|alphaskyblock(?:coop)?");

    enum Context { SHARED, ALPHA_SIDEBAR, UNCONFIRMED }

    static Context resolve(boolean sharedSkyBlock, String authoritativeType, boolean alphaHost, List<String> sidebar) {
        if (authoritativeType != null && !authoritativeType.isBlank()
                && !authoritativeType.equalsIgnoreCase("SKYBLOCK")) return Context.UNCONFIRMED;
        if (sharedSkyBlock || "SKYBLOCK".equalsIgnoreCase(authoritativeType)) return Context.SHARED;
        if (!alphaHost || sidebar.size() < 2 || !isSkyblockTitle(sidebar.getFirst())) return Context.UNCONFIRMED;
        for (int i = 1; i < sidebar.size(); i++) {
            String line = WolfSlayerEvidence.clean(sidebar.get(i)).toLowerCase(Locale.ROOT);
            if (line.startsWith("purse:") || line.startsWith("profile:") || line.startsWith("bits:")
                    || line.startsWith("⏣") || line.startsWith("\uE067") || line.startsWith("\uE020")
                    || line.equals("slayer quest") || line.equals("slayer quest:")) {
                return Context.ALPHA_SIDEBAR;
            }
        }
        return Context.UNCONFIRMED;
    }

    private static boolean isSkyblockTitle(String text) {
        String value = WolfSlayerEvidence.clean(text).toLowerCase(Locale.ROOT);
        return SKYBLOCK_TITLE.matcher(value.replaceAll("[^a-z]", "")).matches();
    }
}
