package ro.unibuc.transitmate.network;

public enum TransportMode {
    BUS("Autobuz"),
    TRAM("Tramvai"),
    METRO("Metrou");

    private final String label;

    TransportMode(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
