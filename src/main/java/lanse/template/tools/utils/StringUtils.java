package lanse.template.tools.utils;

import java.nio.file.Path;

public class StringUtils {

    private static final int MAX_MSG_LEN = 500;

    public static String greatestCommonPrefix(String a, String b) {
        int minLength = Math.min(a.length(), b.length());
        for (int i = 0; i < minLength; i++) {
            if (a.charAt(i) != b.charAt(i)) {
                return a.substring(0, i);
            }
        }
        return a.substring(0, minLength);
    }

    public static String extension(Path p) {
        String name = p.getFileName().toString();
        int index = name.lastIndexOf('.');
        if (index >= 0 && index + 1 < name.length()) {
            return name.substring(index + 1);
        }
        return "";
    }

    public static String without_extension(Path p) {
        String name = p.getFileName().toString();
        int index = name.lastIndexOf('.');
        if (index >= 0 && index + 1 < name.length()) {
            return name.substring(0, index);
        }
        return name;
    }

    public static Path with_new_extension(Path p, String ext) {
        String name = without_extension(p);
        if (p.getParent() != null) {
            return p.getParent().resolve(name + '.' + ext);
        }
        else {
            return p.getFileSystem().getPath(name + '.' + ext);
        }
    }

    public static String abbreviateString(String input, int maxLength) {
        if (input.length() <= maxLength)
            return input;
        else
            return input.substring(0, maxLength-1) + "…";
    }

    public static String abbreviateString(String input) {
        return abbreviateString(input, MAX_MSG_LEN);
    }

    public static String toTitleCase(String input) {
        StringBuilder result = new StringBuilder(input);
        boolean shouldTitleCase = true;
        for (int i = 0; i < result.length(); i++) {
            char ch = result.charAt(i);
            if (ch == '_') ch = ' ';
            if (shouldTitleCase) {
                ch = Character.toTitleCase(ch);
            }
            result.setCharAt(i, ch);
            shouldTitleCase = !Character.isAlphabetic(ch);
        }
        return result.toString();
    }
}
