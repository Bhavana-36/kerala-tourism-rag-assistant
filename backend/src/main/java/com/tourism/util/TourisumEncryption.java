package com.tourism.util;

import java.security.Key;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Component;

@Component
public class TourisumEncryption {
	 private static final String ALGORITHM = "AES";
	  private static final String keyValue = "d0nthackcl0n3tab";

	  public static String encrypt(String ValueToEnc) throws Exception {
	    Key key = generateKey();
	    Cipher c = Cipher.getInstance(ALGORITHM);
	    c.init(Cipher.ENCRYPT_MODE, key);
	    byte[] encvalue = c.doFinal(ValueToEnc.getBytes());
	    String encryptedValue = Base64.getEncoder().encodeToString(encvalue);
	    return encryptedValue;
	  }

	  public static String decrypt(String encryptedValue) throws Exception {
	    Key key = generateKey();
	    Cipher c = Cipher.getInstance(ALGORITHM);
	    c.init(Cipher.DECRYPT_MODE, key);
	    byte[] decodedValue = Base64.getDecoder().decode(encryptedValue);
	    byte[] decValue = c.doFinal(decodedValue);
	    String decodValue = new String(decValue);
	    return decodValue;
	  }

	  private static Key generateKey() throws Exception {
	    Key key = new SecretKeySpec(keyValue.getBytes(), ALGORITHM);
	    return key;
	  }

	  public static void main(String[] args) {
		try {
			System.out.println(encrypt("admin@123"));
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
