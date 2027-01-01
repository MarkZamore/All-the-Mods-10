package lanminecraft.pack.euphoria;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.regex.*;

public final class Popup {
    public static void premain(String args) throws Exception {
        Path dir = Paths.get("config/euphoria_patcher");
        Path file = dir.resolve("settings.toml");
        // On first launch the patcher imports the pack's legacy properties.
        if (Files.isSymbolicLink(dir.getParent()) || Files.isSymbolicLink(dir)
                || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) return;
        String original = Files.readString(file);
        String section = "";
        Matcher lines = Pattern.compile("(?m)^([^\\r\\n]*)").matcher(original);
        Pattern key = Pattern.compile("([ \\t]*doPopUpLogging[ \\t]*=[ \\t]*)true([ \\t]*(?:#.*)?)");
        while (lines.find()) {
            String line = lines.group(1);
            if (line.strip().startsWith("[")) section = line.split("#", 2)[0].strip();
            Matcher setting = key.matcher(line);
            if (!section.equals("[display]") || !setting.matches()) continue;
            String result = original.substring(0, lines.start()) + setting.group(1)
                    + "false" + setting.group(2) + original.substring(lines.end());
            Path temp = Files.createTempFile(dir, "popup-", ".tmp");
            try {
                Files.writeString(temp, result, StandardCharsets.UTF_8);
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temp);
            }
            return;
        }
    }
}
