
package com.wedding.lucky.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * 婚禮房間代碼產生器
 */
@Component
public class RoomCodeGenerator {

    private static final String CHARACTERS =
            "ABCDEFGHJKMNPQRSTUVWXYZ23456789";

    private static final int CODE_LENGTH = 8;

    private final SecureRandom random = new SecureRandom();

    public String generate() {

        StringBuilder code = new StringBuilder(CODE_LENGTH);

        for (int i = 0; i < CODE_LENGTH; i++) {

            int index = random.nextInt(CHARACTERS.length());

            code.append(CHARACTERS.charAt(index));
        }

        return code.toString();
    }
}
