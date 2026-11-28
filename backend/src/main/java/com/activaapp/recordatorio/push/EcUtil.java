package com.activaapp.recordatorio.push;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.security.AlgorithmParameters;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.ECParameterSpec;
import java.security.spec.ECPoint;
import java.security.spec.ECPublicKeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import java.security.interfaces.ECPublicKey;

public final class EcUtil {

    private EcUtil() {
    }

    public static byte[] decodeBase64Url(String value) {
        String padded = value;
        while (padded.length() % 4 != 0) {
            padded += "=";
        }
        return Base64.getUrlDecoder().decode(padded);
    }

    public static String encodeBase64Url(byte[] value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
    }

    public static ECParameterSpec p256Spec() throws GeneralSecurityException {
        AlgorithmParameters parameters = AlgorithmParameters.getInstance("EC");
        parameters.init(new ECGenParameterSpec("secp256r1"));
        return parameters.getParameterSpec(ECParameterSpec.class);
    }

    public static byte[] uncompressed(ECPublicKey key) {
        ECPoint point = key.getW();
        ByteArrayOutputStream out = new ByteArrayOutputStream(65);
        out.write(4);
        out.writeBytes(fixed(point.getAffineX(), 32));
        out.writeBytes(fixed(point.getAffineY(), 32));
        return out.toByteArray();
    }

    public static ECPublicKey publicKeyFromUncompressed(byte[] encoded) throws GeneralSecurityException {
        if (encoded.length != 65 || encoded[0] != 4) {
            throw new GeneralSecurityException("Clave pública EC inválida.");
        }
        BigInteger x = new BigInteger(1, java.util.Arrays.copyOfRange(encoded, 1, 33));
        BigInteger y = new BigInteger(1, java.util.Arrays.copyOfRange(encoded, 33, 65));
        ECPublicKeySpec spec = new ECPublicKeySpec(new ECPoint(x, y), p256Spec());
        return (ECPublicKey) KeyFactory.getInstance("EC").generatePublic(spec);
    }

    public static byte[] fixed(BigInteger value, int length) {
        byte[] bytes = value.toByteArray();
        if (bytes.length == length) {
            return bytes;
        }
        if (bytes.length > length) {
            return java.util.Arrays.copyOfRange(bytes, bytes.length - length, bytes.length);
        }
        byte[] out = new byte[length];
        System.arraycopy(bytes, 0, out, length - bytes.length, bytes.length);
        return out;
    }

    public static byte[] hkdf(byte[] ikm, byte[] salt, byte[] info, int length)
            throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(salt, "HmacSHA256"));
        byte[] prk = mac.doFinal(ikm);

        mac.init(new SecretKeySpec(prk, "HmacSHA256"));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte counter = 1;
        while (out.size() < length) {
            mac.update(info);
            mac.update(counter);
            out.writeBytes(mac.doFinal());
            counter++;
        }
        return java.util.Arrays.copyOf(out.toByteArray(), length);
    }

    public static byte[] derSignatureToJose(byte[] der) throws GeneralSecurityException {
        if (der.length < 8 || der[0] != 0x30) {
            throw new GeneralSecurityException("Firma ECDSA inválida.");
        }
        int offset = 2;
        if (der[offset] != 0x02) {
            throw new GeneralSecurityException("Firma ECDSA inválida.");
        }
        int rLength = der[offset + 1];
        int rStart = offset + 2;
        offset = rStart + rLength;
        if (offset >= der.length || der[offset] != 0x02) {
            throw new GeneralSecurityException("Firma ECDSA inválida.");
        }
        int sLength = der[offset + 1];
        int sStart = offset + 2;

        byte[] r = trimLeadingZeros(der, rStart, rLength);
        byte[] s = trimLeadingZeros(der, sStart, sLength);
        byte[] jose = new byte[64];
        System.arraycopy(r, 0, jose, 32 - r.length, r.length);
        System.arraycopy(s, 0, jose, 64 - s.length, s.length);
        return jose;
    }

    public static String origin(String endpoint) {
        java.net.URI uri = java.net.URI.create(endpoint);
        return uri.getScheme().toLowerCase(Locale.ROOT) + "://" + uri.getAuthority();
    }

    public static long expiracion(int segundos) {
        return Instant.now().plusSeconds(segundos).getEpochSecond();
    }

    private static byte[] trimLeadingZeros(byte[] source, int start, int length) {
        int index = start;
        int end = start + length;
        while (index < end - 1 && source[index] == 0) {
            index++;
        }
        return java.util.Arrays.copyOfRange(source, index, end);
    }
}
