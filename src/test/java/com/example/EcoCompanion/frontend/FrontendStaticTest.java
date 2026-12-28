package com.example.EcoCompanion.frontend;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Test di base del frontend statico (voce 66): i file in
 * {@code src/main/resources/static} esistono, i link interni
 * (href/src/action) risolvono a file esistenti e le pagine con form li
 * dichiarano davvero.
 *
 * <p>Spring serve {@code static/} dalla root: {@code /CSS/styles.css}
 * corrisponde a {@code static/CSS/styles.css}. I percorsi senza
 * estensione (es. {@code /login}, {@code /premi}) sono rotte dei
 * controller e non vengono verificati qui; idem link esterni, ancore e
 * URL costruiti da JavaScript/template.</p>
 */
class FrontendStaticTest {

    private static final Pattern ATTRIBUTI_LINK =
            Pattern.compile("(?:href|src|action)\\s*=\\s*\"([^\"]+)\"", Pattern.CASE_INSENSITIVE);
    private static final Pattern FORM = Pattern.compile("<form\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern INPUT = Pattern.compile("<input\\b", Pattern.CASE_INSENSITIVE);

    @Test
    void esistonoPagineCssEJs() throws IOException {
        Path staticDir = cartellaStatic();
        List<Path> file = elencaFile(staticDir);
        assertTrue(file.stream().anyMatch(p -> nome(p).endsWith(".html")),
                "nessuna pagina HTML in " + staticDir);
        assertTrue(file.stream().anyMatch(p -> nome(p).endsWith(".css")),
                "nessun CSS in " + staticDir);
        assertTrue(file.stream().anyMatch(p -> nome(p).endsWith(".js")),
                "nessun JavaScript in " + staticDir);
    }

    @Test
    void linkInterniRisolvonoAFileEsistenti() throws IOException {
        Path staticDir = cartellaStatic();
        List<String> rotti = new ArrayList<>();
        for (Path pagina : elencaFile(staticDir)) {
            if (!nome(pagina).endsWith(".html")) {
                continue;
            }
            String html = Files.readString(pagina, StandardCharsets.UTF_8);
            Matcher matcher = ATTRIBUTI_LINK.matcher(html);
            while (matcher.find()) {
                String link = matcher.group(1).trim();
                Path bersaglio = risolvi(staticDir, pagina, link);
                if (bersaglio != null && !Files.isRegularFile(bersaglio)) {
                    rotti.add(staticDir.relativize(pagina) + " -> " + link
                            + " (atteso " + staticDir.relativize(bersaglio) + ")");
                }
            }
        }
        assertTrue(rotti.isEmpty(), "Link interni rotti:\n - " + String.join("\n - ", rotti));
    }

    @Test
    void pagineConFormHannoCampiDiInput() throws IOException {
        Path staticDir = cartellaStatic();
        int formTotali = 0;
        for (Path pagina : elencaFile(staticDir)) {
            if (!nome(pagina).endsWith(".html")) {
                continue;
            }
            String html = Files.readString(pagina, StandardCharsets.UTF_8);
            if (FORM.matcher(html).find()) {
                formTotali++;
                assertTrue(INPUT.matcher(html).find(),
                        "form senza campi input in " + staticDir.relativize(pagina));
            }
        }
        assertTrue(formTotali > 0, "nessun form trovato nelle pagine statiche");
    }

    @Test
    void pagineLoginERegistrazioneEsistono() throws IOException {
        Path staticDir = cartellaStatic();
        List<String> nomi = elencaFile(staticDir).stream()
                .map(p -> nome(p).toLowerCase())
                .toList();
        assertTrue(nomi.stream().anyMatch(n -> n.contains("login") && n.endsWith(".html")),
                "pagina di login assente tra: " + nomi);
        assertTrue(nomi.stream().anyMatch(n -> (n.contains("regist") || n.contains("register"))
                        && n.endsWith(".html")),
                "pagina di registrazione assente tra: " + nomi);
        assertFalse(nomi.isEmpty());
    }

    // ------------------------------------------------------------------

    /**
     * Risolve un link interno al file atteso sotto static/, oppure
     * restituisce null se il link non va verificato (esterno, ancora,
     * rotta controller senza estensione, template JS).
     */
    private static Path risolvi(Path staticDir, Path pagina, String link) {
        String percorso = link.split("[?#]")[0];
        if (percorso.isEmpty()
                || percorso.startsWith("http://") || percorso.startsWith("https://")
                || percorso.startsWith("//") || percorso.startsWith("mailto:")
                || percorso.startsWith("tel:") || percorso.startsWith("data:")
                || percorso.startsWith("javascript:")
                || percorso.contains("${") || percorso.contains("{{")) {
            return null;
        }
        String ultimoSegmento = percorso.substring(percorso.lastIndexOf('/') + 1);
        if (!ultimoSegmento.contains(".")) {
            return null; // rotta controller (es. /login, /premi), non un file
        }
        if (percorso.startsWith("/")) {
            return staticDir.resolve(percorso.substring(1)).normalize();
        }
        return pagina.getParent().resolve(percorso).normalize();
    }

    private static Path cartellaStatic() {
        Path corrente = Path.of("").toAbsolutePath();
        for (Path base = corrente; base != null; base = base.getParent()) {
            Path candidata = base.resolve("src/main/resources/static");
            if (Files.isDirectory(candidata)) {
                return candidata;
            }
        }
        return fail("Cartella src/main/resources/static non trovata da " + corrente);
    }

    private static List<Path> elencaFile(Path cartella) throws IOException {
        try (Stream<Path> stream = Files.walk(cartella)) {
            return stream.filter(Files::isRegularFile).sorted().toList();
        }
    }

    private static String nome(Path percorso) {
        return percorso.getFileName().toString();
    }
}
