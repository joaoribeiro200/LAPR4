package commands;

import auth.AuthPrincipal;
import protocol.ProtocolMessage;

public interface Command {
    ProtocolMessage execute(ProtocolMessage request, AuthPrincipal principal);
}