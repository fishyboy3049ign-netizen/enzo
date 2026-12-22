package moneyhud;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.resources.Identifier;

/** Totem pictures used by the jackpot's totem rain. */
public final class Totems {
    public record Totem(String id, String name) {}

    public static final List<Totem> TOTEMS = new ArrayList<>();

    static {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(
                Totems.class.getResourceAsStream("/moneyhud_totems.tsv"), StandardCharsets.UTF_8))) {
            in.lines().forEach(line -> {
                String[] p = line.split("\t");
                TOTEMS.add(new Totem(p[0], p[1]));
            });
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private Totems() {}

    public static Identifier model(String id) {
        return Identifier.fromNamespaceAndPath("moneyhud", id);
    }
}
