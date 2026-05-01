package org.backend.bbms.Utils;

import org.backend.bbms.entity.Donor;
import org.backend.bbms.exception.BadRequestException;

import java.util.Locale;

public final class BloodGroupUtil {

    private BloodGroupUtil() {
    }

    public static Donor.BloodGroup parse(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new BadRequestException("Blood group is required");
        }

        String normalized = value.trim().toUpperCase(Locale.ROOT)
                .replace(" ", "")
                .replace("-", "_NEGATIVE")
                .replace("+", "_POSITIVE");

        try {
            return Donor.BloodGroup.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid blood group: " + value);
        }
    }

    public static String toDisplay(Donor.BloodGroup bloodGroup) {
        return switch (bloodGroup) {
            case A_POSITIVE -> "A+";
            case A_NEGATIVE -> "A-";
            case B_POSITIVE -> "B+";
            case B_NEGATIVE -> "B-";
            case O_POSITIVE -> "O+";
            case O_NEGATIVE -> "O-";
            case AB_POSITIVE -> "AB+";
            case AB_NEGATIVE -> "AB-";
        };
    }
}
