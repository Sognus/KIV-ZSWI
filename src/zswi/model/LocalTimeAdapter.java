package zswi.model;

import java.time.LocalTime;

import javax.xml.bind.annotation.adapters.XmlAdapter;

/**
 * Adapter pro ukladani LocalTime do XML
 *
 */
public class LocalTimeAdapter extends XmlAdapter<String, LocalTime> {

	@Override
	public LocalTime unmarshal(String localTimeString) throws Exception {
		return LocalTime.parse(localTimeString);
	}

	@Override
	public String marshal(LocalTime localTime) throws Exception {
		return localTime.toString();
	}

}
