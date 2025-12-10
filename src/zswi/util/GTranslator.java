package zswi.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import org.json.JSONArray;

/**
 * Prekladac
 * Inspirace na http://archana-testing.blogspot.cz/2016/02/calling-google-translation-api-in-java.html
 */
public class GTranslator {
	
	/** kodovani */
	public static final String ENCODING = "UTF-8";
	
	/** adresa prekladace s pouzityma znackama - viz metoda replace */
	public static final String URL = "https://translate.googleapis.com/translate_a/single?client=gtx&sl={{inputLanguage}}&tl={{outputLanguage}}&dt=t&q={{text}}";
	
	/** prohlizec */
	public static final String FAKE_BROWSER = "Mozilla/5.0";
	
	/**
	 * Vrati prelozeny retezec, v pripade vyjimky vraci puvodni text
	 * @param inputLanguage jazyk vstupu
	 * @param outputLanguage jazyk vystupu
	 * @param text textovy retezec k prekladu
	 * @return prelozeny text
	 */
	public static String translate(String inputLanguage, String outputLanguage, String text) {
		// je-li jazyk vstupu stejny jako jazyk vystupu, nic neprekladat...
		if(inputLanguage.equals(outputLanguage)) {
			return text;
		}
		// jinak proved preklad...
		String translated = text;
		try {
			GTranslator translator = new GTranslator();
			translated = translator.callUrlAndParseResult(inputLanguage, outputLanguage, text);
		} catch(Exception e) {
			e.printStackTrace();
		}
		return translated;
	}
	
	/**
	 * Nahradi znacky v adrese
	 * @param inputLanguage jazyk vstupu
	 * @param outputLanguage jazyk vystupu
	 * @param text textovy retezec k prekladu
	 * @return platna adresa
	 */
	private String replace(String inputLanguage, String outputLanguage, String text) {
		String address = new String(URL);
		address = address.replaceAll("\\{\\{inputLanguage\\}\\}", inputLanguage);
		address = address.replaceAll("\\{\\{outputLanguage\\}\\}", outputLanguage);
		address = address.replaceAll("\\{\\{text\\}\\}", encodeText(text));
		return address;
	}
	
	/**
	 * Prevod textu do zvoleneho kodovani
	 * @param text textovy retezec k prekladu
	 * @return zakodovany text
	 */
	private String encodeText(String text) {
		String string = text;
		try {
			string = URLEncoder.encode(text, ENCODING);
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}
		return string;
	}
	
	/**
	 * Navazani spojeni se serverem
	 * @param inputLanguage jazyk vstupu
	 * @param outputLanguage jazyk vystupu
	 * @param text textovy retezec k prekladu
	 * @return prelozeny text
	 * @throws Exception vyjimka
	 */
	private String callUrlAndParseResult(String inputLanguage, String outputLanguage, String text) throws Exception {
		String url = replace(inputLanguage, outputLanguage, text);    
		URL obj = new URL(url);
		HttpURLConnection con = (HttpURLConnection) obj.openConnection(); 
		con.setRequestProperty("User-Agent", FAKE_BROWSER);
		BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
		String inputLine;
		StringBuffer response = new StringBuffer();
		while ((inputLine = in.readLine()) != null) {
			response.append(inputLine);
		}
		in.close();
		return parseResult(response.toString());
	}

	/**
	 * Zpracovani vysledku, pouziva-li jazyk jinaou znakovou sadu, tak urcite skvela vec
	 * @param inputJson nezpracovany text
	 * @return zpracovany text
	 * @throws Exception vyjimka
	 */
	private String parseResult(String inputJson) throws Exception {
		JSONArray jsonArray = new JSONArray(inputJson);
		JSONArray jsonArray2 = (JSONArray) jsonArray.get(0);
		JSONArray jsonArray3 = (JSONArray) jsonArray2.get(0);
		return jsonArray3.get(0).toString();
	}
	
}
