package com.telemed.platform.prescription.service;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PrescriptionSigningService {

    private static final String SIGNATURE_ALGORITHM = "HmacSHA256";
    private static final String SIGNATURE_VERSION = "clairSante-prescription-v1";

    private final byte[] secret;

    public PrescriptionSigningService(@Value("${app.prescription-signing.secret:}") String configuredSecret) {
        byte[] key = configuredSecret == null ? new byte[0] : configuredSecret.getBytes(StandardCharsets.UTF_8);
        if (!StringUtils.hasText(configuredSecret) || key.length < 32) {
            throw new IllegalStateException("PRESCRIPTION_SIGNING_SECRET must contain at least 32 bytes.");
        }
        this.secret = key;
    }

    public Signature sign(
            UUID prescriptionId,
            UUID appointmentId,
            UUID signerId,
            Instant signedAt,
            String content) {
        String contentSha256 = HexFormat.of().formatHex(
                digest(content.getBytes(StandardCharsets.UTF_8)));
        String signedPayload = String.join("\n",
                SIGNATURE_VERSION,
                prescriptionId.toString(),
                appointmentId.toString(),
                signerId.toString(),
                signedAt.toString(),
                contentSha256);
        try {
            Mac mac = Mac.getInstance(SIGNATURE_ALGORITHM);
            mac.init(new SecretKeySpec(secret, SIGNATURE_ALGORITHM));
            String digitalSignature = HexFormat.of().formatHex(
                    mac.doFinal(signedPayload.getBytes(StandardCharsets.UTF_8)));
            return new Signature(contentSha256, digitalSignature);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Unable to sign the prescription.", exception);
        }
    }

    private static byte[] digest(byte[] content) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(content);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }

    public record Signature(String contentSha256, String digitalSignature) {
    }
}
