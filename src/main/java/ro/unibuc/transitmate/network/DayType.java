package ro.unibuc.transitmate.network;

import java.time.DayOfWeek;
import java.time.LocalDate;

public enum DayType {
    WEEKDAY("Zi lucratoare"),
    WEEKEND("Weekend");

    private final String label;

    DayType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static DayType of(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY ? WEEKEND : WEEKDAY;
    }
}
