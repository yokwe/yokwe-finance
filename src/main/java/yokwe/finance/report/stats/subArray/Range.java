package yokwe.finance.report.stats.subArray;

import yokwe.util.UnexpectedException;

public record Range(int duration, int offset) {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public Range {
		// sanity check
		if (duration < 0 || offset < 0) {
			logger.error("Unexpected value");
			logger.error("  {}", duration);
			logger.error("  {}", offset);
			throw new UnexpectedException("Unexpected value");
		}
	}
}
