package yokwe.finance.report.stats.list;

import yokwe.util.UnexpectedException;

public record IndexRange(int fromIndex, int toIndex) {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public IndexRange {
		// sanity check
		if (fromIndex < 0 || toIndex < 0) {
			logger.error("Unexpected value");
			logger.error("  {}", fromIndex);
			logger.error("  {}", toIndex);
			throw new UnexpectedException("Unexpected value");
		}
	}
}