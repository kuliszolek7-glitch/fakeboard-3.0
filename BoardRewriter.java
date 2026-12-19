package pl.fakeboard;

import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class BoardRewriter {
    private BoardRewriter() {}

    /** "Etykieta: wartosc" - wartosc to cala reszta linii (np. "28d 7h", "77914$"). */
    private static final Pattern LINE;
    static {
        StringBuilder alt = new StringBuilder();
        for (String label : FakeBoardClient.LABELS.values()) {
            if (alt.length() > 0) alt.append('|');
            alt.append(Pattern.quote(label));
        }
        LINE = Pattern.compile("(" + alt + "):[ \\u00a0]*(.*)");
    }

    /** Zwraca przerobiony tekst albo ten sam obiekt, jesli nic nie trzeba zmieniac. */
    public static Text rewrite(Text original) {
        if (FakeBoardClient.OVERRIDES.isEmpty()) return original;

        StringBuilder sb = new StringBuilder();
        List<Style> styles = new ArrayList<>();
        original.visit((style, str) -> {
            for (int i = 0; i < str.length(); i++) {
                sb.append(str.charAt(i));
                styles.add(style);
            }
            return java.util.Optional.empty();
        }, Style.EMPTY);

        String plain = sb.toString();
        Matcher m = LINE.matcher(plain);
        if (!m.find()) return original;

        String override = FakeBoardClient.OVERRIDES.get(m.group(1));
        if (override == null) return original;

        int vs = m.start(2), ve = m.end(2);
        // pusta wartosc (np. "Smierci:") -> uzyj stylu ostatniego znaku
        Style valueStyle = vs < styles.size() ? styles.get(vs) : styles.get(styles.size() - 1);

        String result = plain.substring(0, vs) + override + plain.substring(ve);
        List<Style> resStyles = new ArrayList<>(styles.subList(0, vs));
        for (int i = 0; i < override.length(); i++) resStyles.add(valueStyle);
        resStyles.addAll(styles.subList(ve, styles.size()));

        MutableText out = Text.empty();
        int start = 0;
        for (int i = 1; i <= result.length(); i++) {
            if (i == result.length() || !resStyles.get(i).equals(resStyles.get(start))) {
                out.append(Text.literal(result.substring(start, i)).setStyle(resStyles.get(start)));
                start = i;
            }
        }
        return out;
    }
}
