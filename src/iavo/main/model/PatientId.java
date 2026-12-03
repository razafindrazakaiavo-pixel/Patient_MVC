package iavo.main.model;

import java.util.UUID;

/** Formats acceptés pour les identifiants existants et les nouveaux patients. */
public final class PatientId {
    private PatientId() {
    }

    public static boolean isValid(String id) {
        if (id == null) {
            return false;
        }
        if (id.matches("[0-9]{1,36}")) {
            return true;
        }
        try {
            return UUID.fromString(id).toString().equals(id);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
