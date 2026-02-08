package org.example;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

public class SmtpTester {
    public static void main(String[] args) {
        System.out.println("=== SCÉNARIO 1 : ENVOI SIMPLE ===");
        
        String host = "localhost";
        int port = 25;
        String user = "scenario1"; // Utilisateur cible pour ce test

        try (Socket socket = new Socket(host, port);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {

            readResponse(reader); // 220

            sendCommand(writer, reader, "HELO test");
            sendCommand(writer, reader, "MAIL FROM: <alice@test.com>");
            sendCommand(writer, reader, "RCPT TO: <" + user + "@test.com>");
            sendCommand(writer, reader, "DATA");
            
            writer.println("Subject: Test Scenario 1");
            writer.println("");
            writer.println("Ceci est le test du scenario de base.");
            writer.println(".");
            readResponse(reader); // 250 OK

            sendCommand(writer, reader, "QUIT");

            // Vérification du fichier
            System.out.println("\n--- Vérification du stockage ---");
            checkFileCreated(user);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void sendCommand(PrintWriter writer, BufferedReader reader, String command) throws IOException {
        System.out.println("C: " + command);
        writer.println(command);
        String response = reader.readLine();
        System.out.println("S: " + response);
    }

    private static void readResponse(BufferedReader reader) throws IOException {
        System.out.println("S: " + reader.readLine());
    }

    private static void checkFileCreated(String username) {
        Path userDir = Paths.get("mailserver", username);
        if (!Files.exists(userDir)) {
            System.out.println("ERREUR: Le dossier " + userDir + " n'existe pas.");
            return;
        }

        try (Stream<Path> files = Files.list(userDir)) {
            Optional<Path> lastFile = files
                    .filter(f -> !Files.isDirectory(f))
                    .max(Comparator.comparingLong(f -> f.toFile().lastModified()));

            if (lastFile.isPresent()) {
                System.out.println("SUCCÈS: Email trouvé -> " + lastFile.get().getFileName());
                System.out.println("Contenu du fichier :");
                Files.lines(lastFile.get()).forEach(line -> System.out.println("  > " + line));
            } else {
                System.out.println("ERREUR: Aucun fichier trouvé dans " + userDir);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
