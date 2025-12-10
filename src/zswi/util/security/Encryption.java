package zswi.util.security;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

import sun.misc.BASE64Decoder;
import zswi.util.file.FileExtension;

/**
 * 
 * Třída pro šifrování textového souboru
 *
 *
 */
public class Encryption {

	// Init vector
	private static final String initVector = "UmFuZG9tSW5pdFZlY3Rvcg==";

	// Bytes
	private static byte[] keyValue;

	public static void encryptFile(File file, String key) throws Exception {
		// Dekodovani init vektoru
		String initVector = new String(new BASE64Decoder().decodeBuffer("UmFuZG9tSW5pdFZlY3Rvcg=="),
				StandardCharsets.UTF_8);

		AESCryptoProvider.Key = prepareKey(key);
		AESCryptoProvider.IV = initVector;

		byte[] fileBytes = Files.readAllBytes(file.toPath());
		String fileContent = new String(fileBytes, StandardCharsets.UTF_8);
		String encrypted = AESCryptoProvider.encrypt(fileContent);

		// Overwrite
		FileOutputStream fileOutputStream = new FileOutputStream(file, false);
		byte[] myBytes = encrypted.getBytes();
		fileOutputStream.write(myBytes);
		fileOutputStream.close();

		FileExtension.renameFileExtension(file.getPath(), "floc");

	}

	public static void decryptFile(File file, String key)
			throws NoSuchAlgorithmException, IOException, InvalidKeyException, InvalidAlgorithmParameterException,
			NoSuchPaddingException, IllegalBlockSizeException, BadPaddingException {
		// Dekodovani init vektoru
		String initVector = new String(new BASE64Decoder().decodeBuffer("UmFuZG9tSW5pdFZlY3Rvcg=="),
				StandardCharsets.UTF_8);

		// Priprava klice a init vektoru
		AESCryptoProvider.Key = prepareKey(key);
		AESCryptoProvider.IV = initVector;

		// Precteni souboru, ziskani obsahu, desifrovani
		byte[] fileBytes = Files.readAllBytes(file.toPath());
		String fileContent = new String(fileBytes, StandardCharsets.UTF_8);
		String decrypted = AESCryptoProvider.decrypt(fileContent);

		FileOutputStream fileOutputStream = new FileOutputStream(file, false);
		byte[] myBytes = decrypted.getBytes();
		fileOutputStream.write(myBytes);
		fileOutputStream.close();

		FileExtension.renameFileExtension(file.getPath(), "flo");
	}

	private static byte[] prepareKey(String key) throws NoSuchAlgorithmException {
		String password = key;

		MessageDigest md = MessageDigest.getInstance("SHA-256");
		md.update(password.getBytes());

		byte[] mdbytes = md.digest();
		byte[] keyBytes = new byte[mdbytes.length / 2];

		for (int I = 0; I < keyBytes.length; I++) {
			// using ALL of the 256 bits generated
			keyBytes[I] = (byte) (mdbytes[I] ^ mdbytes[I + keyBytes.length]);
		}

		return keyBytes;

	}
}
