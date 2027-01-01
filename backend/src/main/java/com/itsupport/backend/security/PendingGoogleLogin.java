package com.itsupport.backend.security;

import java.io.Serializable;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicBoolean;

public record PendingGoogleLogin(

        Long userId,

        String googleSubject,

        String email,

        boolean requiresLink,

        long tokenVersion,

        Instant expiresAt

) implements Serializable {

    public static final String SESSION_ATTRIBUTE =
            "PENDING_GOOGLE_LOGIN";

    public static final class OneTimeLogin
            implements Serializable {

        private final PendingGoogleLogin login;

        private final AtomicBoolean consumed =
                new AtomicBoolean(false);

        public OneTimeLogin(PendingGoogleLogin login) {

            this.login = login;
        }

        public boolean isAvailable() {

            return !consumed.get()
                    && Instant.now().isBefore(
                    login.expiresAt()
            );
        }

        public PendingGoogleLogin consume() {

            if (!isAvailable() ||
                    !consumed.compareAndSet(false, true)) {

                return null;
            }

            return login;
        }
    }
}