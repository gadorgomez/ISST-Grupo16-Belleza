package es.dit.isst.glowapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
// @ComponentScan({"es.dit.isst.glowapp", "controller", "repository", "model"})
// @EntityScan({"model"})
public class GlowappApplication {

	public static void main(String[] args) {
		SpringApplication.run(GlowappApplication.class, args);
	}

}
