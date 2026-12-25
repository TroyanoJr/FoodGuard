package com.troyadev.foodguard.service;
import com.troyadev.foodguard.config.SecurityConfig;
import com.troyadev.foodguard.domain.UserAccount;
import com.troyadev.foodguard.dto.AuthDtos.*;
import com.troyadev.foodguard.repository.UserAccountRepository;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private static final long TTL=86400;
    private final UserAccountRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder encoder;
    private final Clock clock;
    private final String dummyHash;
    public AuthService(UserAccountRepository users,PasswordEncoder passwords,JwtEncoder encoder,Clock clock){
        this.users=users;this.passwords=passwords;this.encoder=encoder;this.clock=clock;
        this.dummyHash=passwords.encode(java.util.UUID.randomUUID().toString());
    }
    private String normalize(String username){return username.toLowerCase(Locale.ROOT);}
    private void validate(Credentials input){
        if(input.password().getBytes(StandardCharsets.UTF_8).length>72)
            throw ApiException.bad("PASSWORD_TOO_LONG","Password must be at most 72 UTF-8 bytes");
        if(normalize(input.username()).length()>32) throw ApiException.bad("INVALID_USERNAME","Username too long");
    }
    @Transactional public AuthResponse register(Credentials input){
        validate(input);String username=normalize(input.username());
        if(users.existsByUsername(username)) throw ApiException.conflict("USERNAME_TAKEN","Username already exists");
        UserAccount user;
        try {user=users.saveAndFlush(new UserAccount(username,passwords.encode(input.password()),clock.instant()));}
        catch(DataIntegrityViolationException e){throw ApiException.conflict("USERNAME_TAKEN","Username already exists");}
        return token(user);
    }
    @Transactional(readOnly=true) public AuthResponse login(Credentials input){
        validate(input);var user=users.findByUsername(normalize(input.username()));
        boolean matches=passwords.matches(input.password(),user.map(UserAccount::getPasswordHash).orElse(dummyHash));
        if(user.isEmpty()||!matches) throw new ApiException(HttpStatus.UNAUTHORIZED,"INVALID_CREDENTIALS","Invalid username or password");
        return token(user.get());
    }
    private AuthResponse token(UserAccount user){
        Instant now=clock.instant();
        var claims=JwtClaimsSet.builder().issuer(SecurityConfig.ISSUER).subject(user.getId().toString())
            .issuedAt(now).expiresAt(now.plusSeconds(TTL)).id(java.util.UUID.randomUUID().toString()).build();
        var header=JwsHeader.with(MacAlgorithm.HS256).build();
        String jwt=encoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue();
        return new AuthResponse(jwt,"Bearer",TTL,user.getId(),user.getUsername());
    }
}
