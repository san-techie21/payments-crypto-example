package bank.payments.files;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;

/** The checksum an older partner still expects beside each payment file. */
public final class PartnerFileChecksum {

    private PartnerFileChecksum() {
    }

    public static byte[] of(byte[] paymentFile) throws GeneralSecurityException {
        return MessageDigest.getInstance("MD5").digest(paymentFile);
    }
}
