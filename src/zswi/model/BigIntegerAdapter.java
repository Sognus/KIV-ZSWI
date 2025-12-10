package zswi.model;

import java.math.BigInteger;

import javax.xml.bind.annotation.adapters.XmlAdapter;

/**
 * Adapter pro ukladani BigInteger
 *
 */
public class BigIntegerAdapter extends XmlAdapter<String, BigInteger> {

	@Override
	public BigInteger unmarshal(String bigInteger) throws Exception {
		return new BigInteger(bigInteger);
	}

	@Override
	public String marshal(BigInteger bigInteger) throws Exception {
		return bigInteger.toString();
	}

}
