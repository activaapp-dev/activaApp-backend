package com.activaapp.recordatorio.push;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Clock;
import java.util.Arrays;

@Component
public class VapidKeys {

    private static final String SUBJECT_POR_DEFECTO = "mailto:admin@activaapp.local";

    private final ECPrivateKey privateKey;
    private final String subject;
    private final String publicKeyBase64Url;
    private final int ttlSeconds;

    public VapidKeys(VapidProperties properties, Environment environment) {
        boolean produccion = Arrays.stream(environment.getActiveProfiles()).anyMatch("prod"::equals);
        String subjectConfigurado = properties.getSubject();
        String publicKeyConfigurada = properties.getPublicKey();
        String privateKeyConfigurada = properties.getPrivateKey();

        if (produccion && (esBlanco(subjectConfigurado) || esBlanco(publicKeyConfigurada)
                || esBlanco(privateKeyConfigurada))) {
            throw new IllegalStateException("Faltan claves VAPID en producción.");
        }

        this.subject = esBlanco(subjectConfigurado) ? SUBJECT_POR_DEFECTO : subjectConfigurado;
        this.ttlSeconds = properties.getTtlSeconds() > 0 ? properties.getTtlSeconds() : 86400;

        try {
            KeyPair par;
            if (esBlanco(publicKeyConfigurada) || esBlanco(privateKeyConfigurada)) {
                KeyPairGenerator generador = KeyPairGenerator.getInstance("EC");
                generador.initialize(EcUtil.p256Spec());
                par = generador.generateKeyPair();
            } else {
                KeyFactory fabrica = KeyFactory.getInstance("EC");
                ECPrivateKey clavePrivada = (ECPrivateKey) fabrica.generatePrivate(
                        new PKCS8EncodedKeySpec(EcUtil.decodeBase64Url(privateKeyConfigurada)));
                ECPublicKey clavePublica = EcUtil.publicKeyFromUncompressed(
                        EcUtil.decodeBase64Url(publicKeyConfigurada));
                par = new KeyPair(clavePublica, clavePrivada);
            }
            this.privateKey = (ECPrivateKey) par.getPrivate();
            this.publicKeyBase64Url = EcUtil.encodeBase64Url(
                    EcUtil.uncompressed((ECPublicKey) par.getPublic()));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Claves VAPID inválidas.", ex);
        }
    }

    public String authorization(String endpoint, Clock clock) {
        try {
            String header = EcUtil.encodeBase64Url(
                    "{\"typ\":\"JWT\",\"alg\":\"ES256\"}".getBytes(StandardCharsets.US_ASCII));
            long exp = clock.instant().plusSeconds(12 * 60 * 60).getEpochSecond();
            String claims = EcUtil.encodeBase64Url((
                    "{\"aud\":\"" + escapar(EcUtil.origin(endpoint)) + "\","
                            + "\"exp\":" + exp + ","
                            + "\"sub\":\"" + escapar(subject) + "\"}"
            ).getBytes(StandardCharsets.UTF_8));
            String entrada = header + "." + claims;

            Signature firmador = Signature.getInstance("SHA256withECDSA");
            firmador.initSign(privateKey);
            firmador.update(entrada.getBytes(StandardCharsets.US_ASCII));
            String firma = EcUtil.encodeBase64Url(EcUtil.derSignatureToJose(firmador.sign()));

            return "vapid t=" + entrada + "." + firma + ", k=" + publicKeyBase64Url;
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("No se pudo firmar el token VAPID.", ex);
        }
    }

    public String publicKeyBase64Url() {
        return publicKeyBase64Url;
    }

    public int getTtlSeconds() {
        return ttlSeconds;
    }

    private static boolean esBlanco(String valor) {
        return valor == null || valor.isBlank();
    }

    private static String escapar(String valor) {
        StringBuilder salida = new StringBuilder(valor.length());
        for (char c : valor.toCharArray()) {
            switch (c) {
                case '"' -> salida.append("\\\"");
                case '\\' -> salida.append("\\\\");
                case '\n' -> salida.append("\\n");
                case '\r' -> salida.append("\\r");
                case '\t' -> salida.append("\\t");
                default -> {
                    if (c < 0x20) {
                        salida.append(String.format("\\u%04x", (int) c));
                    } else {
                        salida.append(c);
                    }
                }
            }
        }
        return salida.toString();
    }
}
