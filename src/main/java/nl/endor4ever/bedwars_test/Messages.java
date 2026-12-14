package nl.endor4ever.bedwars_test;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;

/**
 * Eén stijl voor alle berichten van de plugin (alles in het Engels):
 * <ul>
 *   <li>info: grijze tekst, belangrijke woorden en getallen geel ({@link #highlight})</li>
 *   <li>success: groen, error: rood</li>
 *   <li>announce: grote gebeurtenissen voor iedereen, als "LABEL > tekst" met een wit, vet label</li>
 *   <li>spelersnamen en teams altijd in de teamkleur</li>
 *   <li>titels: vette kop (rood = slecht, groen = goed), grijze ondertitel</li>
 * </ul>
 */
public final class Messages {
    public static final NamedTextColor TEXT = NamedTextColor.GRAY;
    public static final NamedTextColor HIGHLIGHT = NamedTextColor.YELLOW;
    public static final NamedTextColor SUCCESS = NamedTextColor.GREEN;
    public static final NamedTextColor ERROR = NamedTextColor.RED;

    private static final String[] NUMERALS = {"I", "II", "III", "IV", "V"};

    private Messages() {
    }

    public static Component info(String text) {
        return Component.text(text, TEXT);
    }

    /** Grijze tekst die uit stukken bestaat, bv. info("You are on team ", team.coloredName(), "!"). */
    public static Component info(Object... parts) {
        Component message = Component.empty().color(TEXT);
        for (Object part : parts) {
            message = message.append(part instanceof ComponentLike c ? c : Component.text(String.valueOf(part)));
        }
        return message;
    }

    public static Component highlight(Object text) {
        return Component.text(String.valueOf(text), HIGHLIGHT);
    }

    public static Component success(String text) {
        return Component.text(text, SUCCESS);
    }

    public static Component error(String text) {
        return Component.text(text, ERROR);
    }

    /** Grote gebeurtenis voor de hele server: "LABEL > " in wit en vet, daarna de tekst. */
    public static Component announce(String label, Component body) {
        return Component.text()
                .append(Component.text(label + " > ", NamedTextColor.WHITE, TextDecoration.BOLD))
                .append(body)
                .build();
    }

    public static Title title(String heading, NamedTextColor color, Component subtitle) {
        return Title.title(Component.text(heading, color, TextDecoration.BOLD), subtitle);
    }

    public static Title title(String heading, NamedTextColor color, Component subtitle, Title.Times times) {
        return Title.title(Component.text(heading, color, TextDecoration.BOLD), subtitle, times);
    }

    /** Romeins cijfer voor niveaus en tiers (1 = I). */
    public static String roman(int number) {
        return number >= 1 && number <= NUMERALS.length ? NUMERALS[number - 1] : String.valueOf(number);
    }
}
