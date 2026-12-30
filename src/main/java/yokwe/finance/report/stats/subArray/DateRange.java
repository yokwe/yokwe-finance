package yokwe.finance.report.stats.subArray;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Objects;

import yokwe.util.UnexpectedException;

public final class DateRange {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();


	public static final int MONTH_PER_YEAR   = 12;  // 12 month per year
	public static final int WEEK_PER_YEAR    = 52;  // 52 week  per year
	public static final int WEEK_PER_3_MONTH = 13;

	private static final int[]  TO_WEEK = {
		0,   // 0 month
		4,   // 1 month
		9,   // 2 month
	};

	public static final int toWeek(int nMonth) {
		int a = nMonth / 3;
		int b = nMonth % 3;
		return WEEK_PER_3_MONTH * a + TO_WEEK[b];
	}

	private static final int[] TO_MONTH = {
		0, 0, 0, 0,     // 4  0 month
		1, 1, 1, 1, 1,  // 5  1 month
		2, 2, 2, 2,     // 4  2 month
	};
	public static final int toMonth(int nWeek) {
		int a = nWeek / WEEK_PER_3_MONTH;
		int b = nWeek % WEEK_PER_3_MONTH;
		return a * 3 + TO_MONTH[b];
	}

	public final int        arrayLength;
	public final int[]      indexArray;
	public final ArrayRange arrayRange;

	public final DateArray  dateArray;
	public final LocalDate  firstDate;
	public final LocalDate  lastPlusOneDate;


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
			for(int i = 0; i < dateArray.length; i++) {
				var date = dateArray[i];
				int days = (int)ChronoUnit.DAYS.between(date, lastDate) + 5;  // 5 to make yesterday as last entry of index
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

//			for(int i = 0; i < 5; i++) {
//				logger.info("indexArray  {}  {}  {}", i, indexArray[i], dateArray[indexArray[i]]);
//			}
//			for(int i = indexArray.length - 5; i < indexArray.length; i++) {
//				logger.info("indexArray  {}  {}  {}", i, indexArray[i], dateArray[indexArray[i]]);
//			}
		}

		this.dateArray       = new DateArray(dateArray, arrayRange);
		this.firstDate       = this.dateArray.getStart();
		this.lastPlusOneDate = this.dateArray.getStopPlusOne();
	}


	@Override
	public String toString() {
		var n = toMonth();
		var y = n / 12;
		var m = n % 12;

		return "{%d.%02d [%s .. %s)}".formatted(y, m, firstDate, lastPlusOneDate);
	}

	public boolean isEmpty() {
		return arrayRange.isEmpty();
	}

	public int toMonth() {
		return DateRange.toMonth(indexArray.length);
	}
	public int toWeek() {
		return indexArray.length;
	}

	public boolean contains(Range range) {
		int nWeek   = toWeek(range.duration());
		int nOffset = toWeek(range.offset());

		var startPos = nOffset;
		var stopPos  = nOffset + nWeek;

		return 0 <= startPos && stopPos <= indexArray.length && startPos <= stopPos;
	}

	public ArrayRange getArrayRange(Range range) {
		int nWeek   = toWeek(range.duration());
		int nOffset = toWeek(range.offset());

		if (!contains(range)) {
			logger.error("out of range");
			logger.error("  range    {}", range);
			logger.error("  nWeek    {}", nWeek);
			logger.error("  nOffset  {}", nOffset);
			logger.error("  length   {}", indexArray.length);
			throw new UnexpectedException("out of range");
		}

		var startIndex       = indexArray[indexArray.length - 1 - nOffset - nWeek];
		var stopIndexPlusOne = indexArray[indexArray.length - 1 - nOffset];

		// check against arrayLength
		Objects.checkFromToIndex(startIndex, stopIndexPlusOne, arrayLength);

		return new ArrayRange(startIndex, stopIndexPlusOne);
	}
	public ArrayRange getRange() {
		return arrayRange;
	}


	public DateArray getDateArray(Range range) {
		var arrayRange = getArrayRange(range);
		return dateArray.subArray(arrayRange);
	}
}