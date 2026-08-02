package com.example.url_shortner;

import com.example.url_shortner.config.ShortenerProperties;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class CodeGenerator {

    private final ShortenerProperties props;
    private final SecureRandom random = new SecureRandom();

    public CodeGenerator(ShortenerProperties props) {
        this.props = props;
    }

    public String generate() {
        char[] alphabet = props.alphabet().toCharArray();
        int len = props.codeLength();
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(alphabet[random.nextInt(alphabet.length)]);
        }
        return sb.toString();
    }
}
