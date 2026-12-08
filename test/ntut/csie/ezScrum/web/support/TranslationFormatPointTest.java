package ntut.csie.ezScrum.web.support;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class TranslationFormatPointTest {

	@Test
	public void testFormatPointWholeNumbersOmitDecimal() {
		assertEquals("0", Translation.formatPoint(0.0));
		assertEquals("0", Translation.formatPoint(-0.0));
		assertEquals("5", Translation.formatPoint(5.0));
		assertEquals("12", Translation.formatPoint(12.0));
		assertEquals("100", Translation.formatPoint(100.0));
	}

	@Test
	public void testFormatPointFractionalNumbersKeepDecimals() {
		assertEquals("0.5", Translation.formatPoint(0.5));
		assertEquals("5.5", Translation.formatPoint(5.5));
		assertEquals("1.25", Translation.formatPoint(1.25));
		assertEquals("10.5", Translation.formatPoint(10.50));
	}

	@Test
	public void testFormatPointNonFiniteReturnsZero() {
		assertEquals("0", Translation.formatPoint(Double.NaN));
		assertEquals("0", Translation.formatPoint(Double.POSITIVE_INFINITY));
		assertEquals("0", Translation.formatPoint(Double.NEGATIVE_INFINITY));
	}
}
