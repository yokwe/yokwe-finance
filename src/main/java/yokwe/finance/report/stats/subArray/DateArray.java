package yokwe.finance.report.stats.subArray;

import java.time.LocalDate;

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
		var n = DateRange.toMonth(arrayRange.length);
		var y  = n / 12;
		var m = (n % 12) + 1;
		return "{%d.%02d %s}".formatted(y, m, super.toString());

//
//		if (arrayRange.duration != -1) {
//			var year  = arrayRange.duration / 12;
//			var month = arrayRange.duration % 12;
//			return "{%d.%02d# %s}".formatted(year, month, super.toString());
//		} else {
//			var period = getPeriod();
//			var totalMonth = period.toTotalMonths();
//			var year  = totalMonth / 12;
//			var month = totalMonth % 12;
//			return "{%d.%02d* %s}".formatted(year, month, super.toString());
//		}
	}

}
