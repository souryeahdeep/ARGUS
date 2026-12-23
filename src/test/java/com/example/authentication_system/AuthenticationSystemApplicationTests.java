package com.example.authentication_system;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;

@SpringBootTest
class AuthenticationSystemApplicationTests {

	@Test
	void contextLoads() {
	}
    @Test
    void checkHash() {
        var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        System.out.println(encoder.matches("harry@123456", "{bcrypt}$2a$10$rB6yu50zvLE2FHVpoDrWVeSk7Q6XlPcCIqA7HC8TGN0Cr4UEoTRNe"));
    }
}
