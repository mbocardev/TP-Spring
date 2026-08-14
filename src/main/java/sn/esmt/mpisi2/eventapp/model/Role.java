package sn.esmt.mpisi2.eventapp.model;

/**
 * Roles applicatifs. Spring Security attend le prefixe "ROLE_" au niveau des
 * GrantedAuthority ; ce prefixe est ajoute dans CustomUserDetailsService.
 */
public enum Role {
    USER,
    ADMIN
}
