package ma.emsi.entities.modules.enums;

import java.time.LocalDate;

public enum Mois {
    JANVIER, FEVRIER, MARS, AVRIL, MAI, JUIN,
    JUILLET, AOUT, SEPTEMBRE, OCTOBRE, NOVEMBRE, DECEMBRE;
    
    public static Mois fromLocalDate(LocalDate date) {
        int month = date.getMonthValue();
        return switch (month) {
            case 1 -> JANVIER;
            case 2 -> FEVRIER;
            case 3 -> MARS;
            case 4 -> AVRIL;
            case 5 -> MAI;
            case 6 -> JUIN;
            case 7 -> JUILLET;
            case 8 -> AOUT;
            case 9 -> SEPTEMBRE;
            case 10 -> OCTOBRE;
            case 11 -> NOVEMBRE;
            case 12 -> DECEMBRE;
            default -> throw new IllegalArgumentException("Mois invalide: " + month);
        };
    }
}
