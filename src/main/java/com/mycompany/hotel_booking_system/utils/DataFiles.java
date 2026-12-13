package com.mycompany.hotel_booking_system.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Handles data files that can't be read (bad JSON, hand-edit typos, ...).
 * Instead of crashing, the services start with an empty list, keep a copy of
 * the broken file next to it, and record a message that MainFrame shows once.
 */
public final class DataFiles {

    private static final Set<String> PROBLEMS = new LinkedHashSet<>();

    private DataFiles() {
    }

    /** Copies the unreadable file to "<name>.broken" so a later save can't lose it. */
    public static synchronized void reportUnreadable(Path file, Exception cause) {
        Path backup = file.resolveSibling(file.getFileName() + ".broken");
        String where;
        try {
            Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
            where = "A copy of the broken file was saved as " + backup.getFileName() + ".";
        } catch (IOException e) {
            where = "Could not make a backup copy, so don't save anything until it's fixed.";
        }
        System.err.println("Could not read " + file + ": " + cause);
        PROBLEMS.add(file.getFileName() + " could not be read (" + cause.getClass().getSimpleName()
                + "), so it was opened as empty.\n" + where);
    }

    /** Returns and clears the messages collected so far. */
    public static synchronized String takeProblems() {
        if (PROBLEMS.isEmpty()) {
            return null;
        }
        String msg = String.join("\n\n", PROBLEMS);
        PROBLEMS.clear();
        return msg;
    }
}
