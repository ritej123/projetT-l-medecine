package com.telemed.platform.prescription.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class PrescriptionSigningServiceTest {

    @Test
    void createsStableContentFingerprintAndMetadataBoundHmac() {
        PrescriptionSigningService service =
                new PrescriptionSigningService("test-prescription-signing-secret-32-bytes");
        UUID prescriptionId = UUID.fromString("930b43a1-5be5-41ec-9e10-6d128e70160e");
        UUID appointmentId = UUID.fromString("930b43a1-5be5-41ec-9e10-6d128e70160f");
        UUID signerId = UUID.fromString("a2b4bd56-bd1f-4a06-a7b5-9141b7c25a5a");
        Instant signedAt = Instant.parse("2026-11-13T14:13:51.235Z");

        PrescriptionSigningService.Signature signature = service.sign(
                prescriptionId, appointmentId, signerId, signedAt, "abc");

        assertThat(signature.contentSha256())
                .isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
        assertThat(signature.digitalSignature()).matches("[0-9a-f]{64}");
        assertThat(service.sign(prescriptionId, appointmentId, signerId, signedAt, "abc"))
                .isEqualTo(signature);
        assertThat(service.sign(prescriptionId, appointmentId, signerId, signedAt, "changed")
                .digitalSignature()).isNotEqualTo(signature.digitalSignature());
        assertThat(service.sign(prescriptionId, appointmentId, UUID.randomUUID(), signedAt, "abc")
                .digitalSignature()).isNotEqualTo(signature.digitalSignature());
    }

    @Test
    void rejectsSigningSecretShorterThan32Bytes() {
        assertThatThrownBy(() -> new PrescriptionSigningService("too-short"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("PRESCRIPTION_SIGNING_SECRET");
    }
}
