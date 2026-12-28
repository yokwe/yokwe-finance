package yokwe.finance.report.stats.subArray;

import java.time.LocalDate;
import java.time.Period;

public class DateArray extends SubArrayObject<LocalDate> {
//	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public DateArray(LocalDate[] array, ArrayRange range) {
		super(array, range);
	}
	public DateArray(LocalDate[] array) {
		super(array);
	}

	@Override
	public DateArray subArray(int startIndex, int stopIndexPlusOne) {
		var newRange = arrayRange.subRange(startIndex, stopIndexPlusOne);
		return new DateArray(array, newRange);
	}

	@Override
	public DateArray subArray(ArrayRange range) {
		return new DateArray(array, range);
	}

	@Override
	public String toString() {
		if (arrayRange.duration != -1) {
			var year  = arrayRange.duration / 12;
			var month = arrayRange.duration % 12;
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
		var dateStart       = array[arrayRange.startIndex];
		var dateStopPlusOne = array[arrayRange.stopIndexPlusOne];
		return Period.between(dateStart, dateStopPlusOne);
	}

}
