package zswi.model;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

import javax.xml.bind.annotation.adapters.XmlAdapter;

public class LocalDateTimeAdapter extends XmlAdapter<String, LocalDateTime> {

	@Override
	public LocalDateTime unmarshal(String v) throws Exception {
		return LocalDateTime.ofEpochSecond(Long.valueOf(v), 0, (ZoneOffset) ZoneOffset.systemDefault());
	}

	@Override
	public String marshal(LocalDateTime v) throws Exception {
		LocalDateTime dateTime = v;
		ZoneId zoneId = ZoneId.systemDefault(); // or: ZoneId.of("Europe/Oslo");
		long epoch = dateTime.atZone(zoneId).toEpochSecond();
		return String.valueOf(epoch);
	}

}
