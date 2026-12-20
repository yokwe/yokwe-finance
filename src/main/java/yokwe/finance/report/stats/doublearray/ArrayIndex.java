package yokwe.finance.report.stats.doublearray;

import yokwe.util.ToString;
import yokwe.util.UnexpectedException;

public class ArrayIndex {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final int startIndex;
	public final int stopIndexPlusOne;
	public final int length;

	public ArrayIndex(int startIndex, int stopIndexPlusOne) {
		this.startIndex       = startIndex;
		this.stopIndexPlusOne = stopIndexPlusOne;
		this.length           = stopIndexPlusOne - startIndex;

		// sanity check
		if (startIndex < 0 || stopIndexPlusOne < 0 || length < 0) {
			logger.error("Unexpected value");
			logger.error("  {}", startIndex);
			logger.error("  {}", stopIndexPlusOne);
			throw new UnexpectedException("Unexpected value");
		}
	}
	public ArrayIndex(double[] array) {
		this(0, array.length);
	}
	public <T> ArrayIndex(T[] array) {
		this(0, array.length);
	}

	@Override
	public String toString() {
		return ToString.withFieldName(this);
	}
}
