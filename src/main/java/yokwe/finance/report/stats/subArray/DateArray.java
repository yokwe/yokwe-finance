package yokwe.finance.report.stats.subArray;

import java.time.LocalDate;
import java.time.Period;

public class DateArray extends SubArrayObject<LocalDate> {
//	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public DateArray(LocalDate[] array, Range range) {
		super(array, range);
	}
	public DateArray(LocalDate[] array) {
		super(array);
	}

	@Override
	public DateArray subArray(int startIndex, int stopIndexPlusOne) {
		var newRange = range.subRange(startIndex, stopIndexPlusOne);
		return new DateArray(array, newRange);
	}

	@Override
	public DateArray subArray(Range range) {
		return new DateArray(array, range);
	}

	@Override
	public String toString() {
		if (range.duration != -1) {
			var year  = range.duration / 12;
			var month = range.duration % 12;
			return "{%d.%02d# %s}".formatted(year, month, super.toString());
		} else {
			var period = getPeriod();
			var totalMonth = period.toTotalMonths();
			var year  = totalMonth / 12;
			var month = totalMonth % 12;
			return "{%d.%02d* %s}".formatted(year, month, super.toString());
		}
	}

	public Period getPeriod() {
		var dateA = array[range.startIndex];
		var dateB = array[range.stopIndexPlusOne];
		return Period.between(dateA, dateB);
	}

}
