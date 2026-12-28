package yokwe.finance.report.stats.subArray;

import java.time.LocalDate;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Objects;

import yokwe.util.UnexpectedException;

public final class DateRange {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static final int   WEEK_PER_YEAR  = 52;  // 52 week (364 day) for 1 year
	public static final int   MONTH_PER_YEAR = 12;  // 12 month for 1 year
	public static final float WEEK_PER_MONTH = (float)WEEK_PER_YEAR / (float)MONTH_PER_YEAR;

	public static final int toWeek(int nMonth) {
		int year  = nMonth / 12;
		int month = nMonth % 12;
		return (year * WEEK_PER_YEAR) + Math.round(month * WEEK_PER_MONTH);
	}

	public final int        arrayLength;
	public final int[]      indexArray;
	public final ArrayRange arrayRange;

	public final DateArray  dateArray;
	public final LocalDate  firstDate;
	public final LocalDate  lastPlusOneDate;
	public final Period     period; // YY.MM


	public DateRange(LocalDate[] dateArray) {
		Objects.requireNonNull(dateArray);

		arrayLength = dateArray.length;

		// special case  -  dateArray is empty
		if (dateArray.length < 14) {
			indexArray = new int[0];
			arrayRange = new ArrayRange(0, 0);
		} else {
			var lastDate = dateArray[dateArray.length - 1];
			var lastWeekNumber = -1;

			var list = new ArrayList<Integer>((dateArray.length / 5) + 1);
			for(int i = 1; i < dateArray.length; i++) {
				var date = dateArray[i];
				int days = (int)ChronoUnit.DAYS.between(date, lastDate) + 6;
				var weekNumber = days / 7;

				if (lastWeekNumber != weekNumber) {
					if (lastWeekNumber == -1) {
						lastWeekNumber = weekNumber;
					} else {
						list.add(i);
						lastWeekNumber = weekNumber;
					}
				}
			}

			indexArray = list.stream().mapToInt(o -> o).toArray();
			arrayRange = new ArrayRange(indexArray[0], indexArray[indexArray.length - 1]);

//			for(int i = 20; i < 28; i++) {
//				logger.info("indexArray  {}  {}  {}", i, indexArray[i], dateArray[indexArray[i]]);
//			}
//			for(int i = indexArray.length - 3; i < indexArray.length; i++) {
//				logger.info("indexArray  {}  {}  {}", i, indexArray[i], dateArray[indexArray[i]]);
//			}
		}

		this.dateArray       = new DateArray(dateArray, arrayRange);
		this.firstDate       = this.dateArray.getStart();
		this.lastPlusOneDate = this.dateArray.getStopPlusOne();
		this.period          = this.dateArray.getPeriod();
	}


	@Override
	public String toString() {
		return dateArray.toString();
	}

	public boolean isEmpty() {
		return arrayRange.isEmpty();
	}


	// NOTE unit of duration and offset is month
	public boolean contains(int duration, int offset) {
		int nWeek   = toWeek(duration);
		int nOffset = toWeek(offset);

		var startPos = nOffset;
		var stopPos  = nOffset + nWeek;
		return 0 <= startPos && stopPos < indexArray.length && startPos <= stopPos;
	}

	// NOTE unit of duration and offset is month
	public ArrayRange getArrayRange(Range range) {
		return getArrayRange(range.duration, range.offset);
	}
	public ArrayRange getArrayRange(int duration, int offset) {
		int nWeek   = toWeek(duration);
		int nOffset = toWeek(offset);

		if (!contains(duration, offset)) {
			logger.error("out of range");
			logger.error("  duration {}", duration);
			logger.error("  offset   {}", offset);
			logger.error("  nWeek    {}", nWeek);
			logger.error("  nOffset  {}", nOffset);
			logger.error("  length   {}", indexArray.length);
			throw new UnexpectedException("out of range");
		}

		var startIndex       = indexArray[indexArray.length - 1 - nOffset - nWeek];
		var stopIndexPlusOne = indexArray[indexArray.length - 1 - nOffset];

		// check against arrayLength
		Objects.checkFromToIndex(startIndex, stopIndexPlusOne, arrayLength);

		return new ArrayRange(startIndex, stopIndexPlusOne, duration);
	}
	public ArrayRange getRange() {
		return arrayRange;
	}

	// NOTE unit of duration and offset is month
	public Period getPeriod(int duration, int offset) {
		var range = getArrayRange(duration, offset);
		return getPeriod(range);
	}
	public Period getPeriod(ArrayRange range) {
		return dateArray.subArray(range).getPeriod();
	}

	public DateArray getDateArray(Range range) {
		var arrayRange = getArrayRange(range);
		return dateArray.subArray(arrayRange);
	}
}