package lanse.template.tools.utils;

import lanse.template.Storage;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.logging.*;
import java.util.regex.Pattern;

/** Written by James
 * <br><br>
 * This class stores the Log files, and deletes the old ones. **/
public class LogManager {

    private static final Path logDir = Path.of(Storage.dataDir, "logs");
    private static final Pattern numberedLogPattern = Pattern.compile("game\\d*.\\d+.log");
    private static final String latestLogName = "game-latest.log";

    //TODO: make this a setting (but a more hidden one)
    private static final int OLD_LOGS_TO_KEEP = 10;

    public static Path getLogDir() {
        return logDir;
    }

    public static void enableFileLogging() throws IOException {
        // Not strictly about file logging, but while we're here make sure the terminal and file can display FINE messages
        Logger.getGlobal().setLevel(Level.FINE);
        Arrays.stream(Logger.getGlobal().getParent().getHandlers()).forEach(h -> {if (h instanceof ConsoleHandler console) console.setLevel(Level.FINE);});

        clearOldLogs(); //QUESTION: it's nice to have this logged to the file, but should it instead run before we create a new one?
        moveOlderLogFiles();
        Path logFile = logDir.resolve(latestLogName);
        Files.createDirectories(logDir);
        FileHandler fileHandler = new FileHandler(logFile.toString());
        fileHandler.setLevel(Level.FINE);
        fileHandler.setFormatter(new SimpleFormatter()); // Defaults to XML, which we don't need yet
        Logger.getGlobal().addHandler(fileHandler);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> Arrays.stream(Logger.getGlobal().getHandlers()).filter((handler) -> handler instanceof FileHandler).forEach(Handler::close)));
    }

    private static void moveOlderLogFiles() throws IOException {
        Path latest = logDir.resolve(latestLogName);
        if (latest.toFile().exists()) {
            Files.move(latest, logDir.resolve(nextFilenamePattern()));
        }
    }

    private static String nextFilenamePattern() {
        File[] logFiles = logDir.toFile().listFiles();
        assert logFiles != null;
        Optional<File> lastFile = Arrays.stream(logFiles)
                .filter((file) -> numberedLogPattern.matcher(file.getName()).matches())
                //TODO: sort based on filename, so accidentally modifying one doesn't overwrite your newer ones
                .sorted(Comparator.comparing(File::lastModified))
                .reduce((_, second) -> second);
        return lastFile.map(LogManager::incrementName).orElse("game.0.log");
    }

    private static String incrementName(File in) {
        String[] split = in.getName().split("\\.");
        int num = Integer.parseInt(split[split.length - 2]);
        split[split.length - 2] = String.valueOf(num + 1);
        return String.join(".", split);
    }

    private static void clearOldLogs() {
        File[] logFiles = logDir.toFile().listFiles();
        if (logFiles != null) {
            List<File> filesToDelete = Arrays.stream(logFiles)
                    .filter((file) -> numberedLogPattern.matcher(file.getName()).matches())
                    //TODO: sort based on name, so that accidentally editing an older one doesn't keep it around for too long
                    .sorted(Comparator.comparing(File::lastModified).reversed())
                    .skip(OLD_LOGS_TO_KEEP - 1).toList();
            for (File f : filesToDelete) {
                try {
                    Files.delete(f.toPath());
                } catch (IOException e) {
                    Logger.getGlobal().log(Level.INFO, MessageFormat.format("UnableToDeleteLogFile", f), e);
                }
            }
        }
    }

    private static void openLogDirButton(JFrame frame) {
        JButton button = new JButton(new AbstractAction("OpenLogDirectory") {
            @Override
            public void actionPerformed(ActionEvent e) {
                Desktop.open(getLogDir().toUri());
            }
        });
        frame.add(button);
        button.setVisible(true);
        button.requestFocus();
    }
}
