package com.activaapp.recordatorio.push;

import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.security.interfaces.ECPublicKey;
import java.util.Arrays;

@Component
public class WebPushCipher {

    private static final byte[] INFO = "WebPush: info\0".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] INFO_CEK = "Content-Encoding: aes128gcm\0".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] INFO_NONCE = "Content-Encoding: nonce\0".getBytes(StandardCharsets.US_ASCII);

    private final SecureRandom aleatorio = new SecureRandom();

    public byte[] cifrar(byte[] payload, String p256dh, String auth) throws GeneralSecurityException {
        ECPublicKey publicaSuscriptor = EcUtil.publicKeyFromUncompressed(EcUtil.decodeBase64Url(p256dh));
        byte[] secretoAuth = EcUtil.decodeBase64Url(auth);

        KeyPairGenerator generador = KeyPairGenerator.getInstance("EC");
        generador.initialize(EcUtil.p256Spec());
        KeyPair parServidor = generador.generateKeyPair();

        KeyAgreement acuerdo = KeyAgreement.getInstance("ECDH");
        acuerdo.init(parServidor.getPrivate());
        acuerdo.doPhase(publicaSuscriptor, true);
        byte[] compartido = acuerdo.generateSecret();

        byte[] publicaServidor = EcUtil.uncompressed((ECPublicKey) parServidor.getPublic());
        byte[] publicaSuscriptorBytes = EcUtil.uncompressed(publicaSuscriptor);
        byte[] info = concatenar(INFO, publicaSuscriptorBytes, publicaServidor);
        byte[] ikm = EcUtil.hkdf(compartido, secretoAuth, info, 32);

        byte[] salt = new byte[16];
        aleatorio.nextBytes(salt);
        byte[] cek = EcUtil.hkdf(ikm, salt, INFO_CEK, 16);
        byte[] nonce = EcUtil.hkdf(ikm, salt, INFO_NONCE, 12);

        byte[] plano = Arrays.copyOf(payload, payload.length + 1);
        plano[payload.length] = 0x02;

        Cipher cifrador = Cipher.getInstance("AES/GCM/NoPadding");
        cifrador.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(cek, "AES"), new GCMParameterSpec(128, nonce));
        byte[] cifrado = cifrador.doFinal(plano);

        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        salida.writeBytes(salt);
        escribirEntero(salida, plano.length);
        salida.write(publicaServidor.length);
        salida.writeBytes(publicaServidor);
        salida.writeBytes(cifrado);
        return salida.toByteArray();
    }

    private static byte[] concatenar(byte[]... partes) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        for (byte[] parte : partes) {
            salida.writeBytes(parte);
        }
        return salida.toByteArray();
    }

    private static void escribirEntero(ByteArrayOutputStream salida, int valor) {
        salida.write((valor >>> 24) & 0xff);
        salida.write((valor >>> 16) & 0xff);
        salida.write((valor >>> 8) & 0xff);
        salida.write(valor & 0xff);
    }
}
