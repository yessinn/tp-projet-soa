package tn.fss.gpc.xml;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Sous Windows, la console écrit par défaut dans l'encodage du système (Cp1252) :
 * les accents s'affichent mal dans IntelliJ. On force l'UTF-8 au démarrage des programmes console.
 */
public final class ConsoleUtf8 {

    private ConsoleUtf8() {
    }

    public static void activer() {
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, StandardCharsets.UTF_8));
    }
}
