package com.shodrone.presentation.users;

import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.visitor.Visitor;
import eapli.framework.infrastructure.authz.domain.model.Role;

import java.util.stream.Collectors;

/**
 * {@code SystemUserPrinter} implements the {@link Visitor} interface for {@link SystemUser}
 * and is responsible for printing user details in a formatted manner.
 *
 * <p>This printer is typically used in list-based UIs, such as {@link ListUsersUI},
 * to display user information in a tabular format.</p>
 */
@SuppressWarnings({ "squid:S106" }) // Suppresses warning for System.out usage
public class SystemUserPrinter implements Visitor<SystemUser> {

    /**
     * Prints the details of a {@link SystemUser} in a tabular row format.
     *
     * @param visitee the {@link SystemUser} instance to print
     */
    @Override
    public void visit(final SystemUser visitee) {
        String rolesStr = visitee.roleTypes().stream()
                .map(Role::toString)  // perfectly fine, returns roleName string
                .collect(Collectors.joining(", "));

        System.out.printf(
                "%-10s%-30s%-30s%-30s%n",
                visitee.username(),
                visitee.name().firstName(),
                visitee.name().lastName(),
                rolesStr
        );
    }


}
