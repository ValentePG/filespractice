package dev.valente.apideenviodearquivo.converter;

import org.springframework.stereotype.Component;

import java.util.Base64;

@Component
public class Conversor {

    public byte[] convertToByte(String texto) {
        return Base64.getDecoder().decode(texto);
    }

    public String convertToBase64(byte[] binario) {
        return Base64.getEncoder().encodeToString(binario);
    }
}
