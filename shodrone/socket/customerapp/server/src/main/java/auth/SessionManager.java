package auth;

import java.net.InetAddress;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {
    private static final Map<String, AuthPrincipal> activeSessions = new ConcurrentHashMap<>();
    private final AuthService authService;

    public SessionManager(AuthService authService) {
        this.authService = authService;
    }

    public Optional<String> login(String username, String password, InetAddress clientIP) {
        Optional<AuthPrincipal> authResult = authService.login(username, password);

        if (authResult.isPresent()) {
            String ipAddress = clientIP.getHostAddress();
            AuthPrincipal principal = authResult.get();
            activeSessions.put(ipAddress, principal);
            return Optional.of("Login successful");
        }

        return Optional.empty();
    }

    public boolean isAuthenticated(InetAddress clientIP) {
        return activeSessions.containsKey(clientIP.getHostAddress());
    }

    public Optional<AuthPrincipal> getSession(InetAddress clientIP) {
        return Optional.ofNullable(activeSessions.get(clientIP.getHostAddress()));
    }

    public void logout(InetAddress clientIP) {
        activeSessions.remove(clientIP.getHostAddress());
    }

    public void clearExpiredSessions() {
        // Could implement session timeout logic here
    }
}