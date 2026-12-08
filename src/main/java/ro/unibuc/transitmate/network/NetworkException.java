package ro.unibuc.transitmate.network;

public class NetworkException extends RuntimeException {

    private final NetworkError error;

    public NetworkException(NetworkError error) {
        super(error.getMessage());
        this.error = error;
    }

    public NetworkError getError() {
        return error;
    }
}
