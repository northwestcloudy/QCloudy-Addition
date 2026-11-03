package cloudy.autume.addition.weather;

import cloudy.autume.addition.tracker.IslandArea;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Reads Hypixel's custom-font weather symbol, without requiring a weather name. */
final class IslandWeatherScoreboardParser {
    private static final Pattern CLOCK = Pattern.compile(
            "(?i)(?:1[0-2]|0?[1-9]):[0-5][0-9]\\s*(?:am|pm)");

    private IslandWeatherScoreboardParser() {
    }

    static boolean containsWeatherGlyph(List<String> lines) {
        return lines.stream().flatMapToInt(String::codePoints)
                .anyMatch(IslandWeatherCatalog.instance()::isWeatherGlyph);
    }

    static IslandWeatherParser.ParseResult parse(IslandArea island, List<String> lines) {
        IslandWeatherCatalog catalog = IslandWeatherCatalog.instance();
        Set<Integer> observed = new LinkedHashSet<>();
        String evidence = "";
        for (String line : lines) {
            List<Integer> glyphs = line.codePoints().filter(catalog::isWeatherGlyph).boxed().toList();
            if (glyphs.isEmpty()) continue;
            // A dedicated weather symbol may stand alone, or share the actual
            // SkyBlock clock row. Player/guild/event names are not weather.
            boolean standalone = line.codePoints().allMatch(codePoint ->
                    Character.isWhitespace(codePoint) || catalog.isWeatherGlyph(codePoint));
            StringBuilder clockText = new StringBuilder();
            line.codePoints().filter(codePoint -> !catalog.isWeatherGlyph(codePoint)
                            && codePoint != '\u2600' && codePoint != '\u263d' && codePoint != '\u263e')
                    .forEach(clockText::appendCodePoint);
            if (!standalone && !CLOCK.matcher(clockText.toString().trim()).matches()) continue;
            observed.addAll(glyphs);
            evidence = line;
        }
        // A weather from another island or conflicting rows cannot establish
        // which symbol is current. Do not take whichever was encountered first.
        if (observed.size() != 1) return IslandWeatherParser.ParseResult.unrecognized();
        String received = evidence;
        return catalog.findGlyph(island, observed.iterator().next())
                .map(weather -> IslandWeatherParser.ParseResult.active(new WeatherSnapshot(
                        island, weather, -1L, WeatherSnapshot.EvidenceSource.SCOREBOARD, received)))
                .orElseGet(IslandWeatherParser.ParseResult::unrecognized);
    }
}
