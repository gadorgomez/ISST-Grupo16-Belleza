package es.dit.isst.glowapp;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BCryptTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        System.out.println("admin1:");
        System.out.println(encoder.encode("admin123")); 
        System.out.println("Aitana:");
        System.out.println(encoder.encode("12345"));
        System.out.println("glowapp:");
        System.out.println(encoder.encode("glowapp")); 
        System.out.println("Dublin BarberShop:");
        System.out.println(encoder.encode("elduncan")); 
        System.out.println("Peluquería Imagen:");
        System.out.println(encoder.encode("12345"));  
    }
}

//UPDATE CLIENTE SET PASSWORD = '' WHERE NOMBRE = '';