package com.firstclub.membership;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Boots the FirstClub membership service. Component scanning starts from this
 * package, picking up @Service, @Repository, @RestController and @Configuration
 * beans across the subpackages.
 */
@SpringBootApplication
public class FirstClubApplication {

    public static void main(String[] args) {
        SpringApplication.run(FirstClubApplication.class, args);
    }
}
