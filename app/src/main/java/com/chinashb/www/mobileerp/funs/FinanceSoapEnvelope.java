package com.chinashb.www.mobileerp.funs;

import android.content.Context;
import android.util.Base64;

import com.chinashb.www.mobileerp.R;
import com.chinashb.www.mobileerp.basicobject.WsResult;

import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.UUID;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/** Codex by - John - 2026-12-28 - 财务SOAP请求及回执使用Compact JWE。 */
final class FinanceSoapEnvelope {
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final int BASE64_FLAGS = Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING;
    private static final String REQUEST_HEADER =
            "{\"alg\":\"RSA-OAEP\",\"enc\":\"A256GCM\",\"typ\":\"EOS-Finance-Request\"}";
    private static final String REPLY_HEADER =
            "{\"alg\":\"dir\",\"enc\":\"A256GCM\",\"typ\":\"EOS-Finance-Reply\"}";

    private final String nonce = UUID.randomUUID().toString();
    private final byte[] replyKey = new byte[32];
    private final SecureRandom random = new SecureRandom();

    String seal(Context context, String action, String token, String queryJson) throws Exception {
        byte[] contentKey = new byte[32];
        byte[] iv = new byte[12];
        random.nextBytes(contentKey);
        random.nextBytes(replyKey);
        random.nextBytes(iv);
        JSONObject body = new JSONObject();
        body.put("Nonce", nonce);
        body.put("Timestamp", System.currentTimeMillis() / 1000L);
        body.put("ReplyKey", encode(replyKey));
        body.put("Action", action);
        body.put("SessionToken", token == null ? "" : token);
        body.put("QueryJson", queryJson);

        // 公钥随已签名APP发布，绝不从要连接的HTTP站点临时下载替换。
        X509Certificate certificate;
        try (InputStream stream = context.getResources().openRawResource(R.raw.finance_soap_public)) {
            certificate = (X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(stream);
        }
        certificate.checkValidity();
        Cipher wrapper = Cipher.getInstance("RSA/ECB/OAEPWithSHA-1AndMGF1Padding");
        wrapper.init(Cipher.ENCRYPT_MODE, certificate.getPublicKey());
        String header = encode(REQUEST_HEADER.getBytes(UTF8));
        byte[] encryptedKey = wrapper.doFinal(contentKey);
        byte[] encrypted = aead(Cipher.ENCRYPT_MODE, contentKey, iv, header, body.toString().getBytes(UTF8));
        int tagOffset = encrypted.length - 16;
        return header + "." + encode(encryptedKey) + "." + encode(iv) + "."
                + encode(Arrays.copyOf(encrypted, tagOffset)) + "." + encode(Arrays.copyOfRange(encrypted, tagOffset, encrypted.length));
    }

    WsResult open(String packet) throws Exception {
        if (packet == null || packet.length() > 2_000_000) {
            throw new GeneralSecurityException("Invalid finance response");
        }
        String[] parts = packet.split("\\.", -1);
        if (parts.length != 5 || !encode(REPLY_HEADER.getBytes(UTF8)).equals(parts[0]) || !parts[1].isEmpty()) {
            throw new GeneralSecurityException("Invalid finance response");
        }
        byte[] iv = decode(parts[2]);
        byte[] payload = decode(parts[3]);
        byte[] tag = decode(parts[4]);
        if (iv.length != 12 || tag.length != 16) {
            throw new GeneralSecurityException("Invalid finance response");
        }
        byte[] ciphertext = Arrays.copyOf(payload, payload.length + tag.length);
        System.arraycopy(tag, 0, ciphertext, payload.length, tag.length);
        byte[] json = aead(Cipher.DECRYPT_MODE, replyKey, iv, parts[0], ciphertext);
        JSONObject body = new JSONObject(new String(json, UTF8));
        if (!nonce.equals(body.getString("Nonce"))) {
            throw new GeneralSecurityException("Finance response not for this request");
        }
        WsResult result = new WsResult();
        result.setResult(body.getBoolean("Result"));
        result.setInfo(body.optString("Info", ""));
        result.setErrorInfo(body.optString("ErrorInfo", ""));
        result.setID(body.getLong("ID"));
        return result;
    }

    private static byte[] aead(int mode, byte[] key, byte[] iv, String header, byte[] input)
            throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
        cipher.updateAAD(header.getBytes(UTF8));
        return cipher.doFinal(input);
    }

    private static String encode(byte[] value) {
        return Base64.encodeToString(value, BASE64_FLAGS);
    }

    private static byte[] decode(String value) throws GeneralSecurityException {
        if (value.isEmpty() || !value.matches("[A-Za-z0-9_-]+")) {
            throw new GeneralSecurityException("Invalid finance response encoding");
        }
        return Base64.decode(value, BASE64_FLAGS);
    }
}
