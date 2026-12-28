package yokwe.finance.report.stats.subArray;

import yokwe.util.UnexpectedException;

public final class Range {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	final int duration;
	final int offset;

	public Range(int duration, int offset) {
		// sanity check
		if (duration < 0 || offset < 0) {
			logger.error("Unexpected value");
			logger.error("  {}", duration);
			logger.error("  {}", offset);
			throw new UnexpectedException("Unexpected value");
		}

		this.duration = duration;
		this.offset   = offset;
	}

	@Override
	public String toString() {
		return "{%d  %d}".formatted(duration, offset);
	}
}
