package ro.unibuc.transitmate.network;

public enum NetworkError {
    FIRST_STOP_NOT_AT_ZERO("Prima statie a liniei trebuie sa fie la minutul 0."),
    TIME_NOT_INCREASING("Timpul trebuie sa fie mai mare decat la statia anterioara."),
    STOP_ALREADY_ON_LINE("Statia este deja pe aceasta linie."),
    LINE_NEEDS_TWO_STOPS("Linia trebuie sa aiba cel putin doua statii."),
    DUPLICATE_TRIP("Exista deja o cursa la aceasta ora pentru acest tip de zi."),
    BLANK_NAME("Numele nu poate fi gol."),
    DUPLICATE_STOP("Exista deja o statie cu acest nume."),
    DUPLICATE_LINE("Exista deja o linie cu acest numar."),
    STOP_IN_USE("Statia este folosita pe o linie si nu poate fi stearsa."),
    NO_STOPS("Linia nu are statii."),
    NOT_FOUND("Elementul cautat nu exista.");

    private final String message;

    NetworkError(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
