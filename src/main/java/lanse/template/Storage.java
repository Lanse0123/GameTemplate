package lanse.template;

import dev.dirs.ProjectDirectories;
import lanse.template.tools.utils.StringUtils;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Written by Lanse and James
 * <br><br>
 * The Main storage class. Many other classes make use of the directories from this class for ease of access. **/
public class Storage {

    //FIXME: replace Template / YourGame with your name and the Project name
    public static final ProjectDirectories projectDirectories = ProjectDirectories.from("dev", "Template", "YourGame");

    public static final String dataDir = projectDirectories.dataDir;


    public static Path getTempPathFor(Path file) throws IOException {
        return Files.createTempFile(file.getParent(), StringUtils.without_extension(file) + ".", "." + StringUtils.extension(file));
    }

    public static void saveAtomic(Path src, Path dest) throws IOException {
        try {
            Files.move(src, dest, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (AtomicMoveNotSupportedException ex) {
            throw new RuntimeException("AtomicMoveNotSupported", ex);
        }
    }
}
