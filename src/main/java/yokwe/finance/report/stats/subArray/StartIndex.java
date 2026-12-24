package yokwe.finance.report.stats.subArray;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Objects;

import yokwe.util.UnexpectedException;

public final class StartIndex {
	static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public final int          arrayLength;
	public final int[]        indexArray;
	public final Index        index;

	public final SubArrayObject<LocalDate> dateArray;
	public final LocalDate                 firstDate;
	public final LocalDate                 lastDate;


	public StartIndex(LocalDate[] dateArray) {
		Objects.requireNonNull(dateArray);

		arrayLength = dateArray.length;

		// special case  -  dateArray is empty
		if (dateArray.length < 14) {
			indexArray = new int[0];
			index      = new Index(0, 0);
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
			index = new Index(indexArray[0], indexArray[indexArray.length - 1]);

//				for(int i = 0; i < 3; i++) {
//					logger.info("indexArray  {}  {}  {}", i, indexArray[i], dateArray[indexArray[i]]);
//				}
//				for(int i = indexArray.length - 3; i < indexArray.length; i++) {
//					logger.info("indexArray  {}  {}  {}", i, indexArray[i], dateArray[indexArray[i]]);
//				}
		}

		this.dateArray = new SubArrayObject<>(dateArray, index);
		this.firstDate = this.dateArray.getFirst();
		this.lastDate  = this.dateArray.getLast();
	}


	@Override
	public String toString() {
		return dateArray.toString();
	}

	public boolean isEmpty() {
		return index.isEmpty();
	}

	public boolean contains(int nWeek, int nOffset) {
		if (nWeek <= 0 || nOffset < 0) {
			logger.error("Unexpected value");
			logger.error("  nWeek    {}", nWeek);
			logger.error("  nOffset  {}", nOffset);
			throw new UnexpectedException("Unexpected value");
		}
		var pos = nOffset + nWeek;
		return 0 <= pos && pos < indexArray.length;
	}

	public Index getIndex(int nWeek, int nOffset) {
		if (!contains(nWeek, nOffset)) {
			logger.error("out of range");
			logger.error("  nWeek    {}", nWeek);
			logger.error("  nOffset  {}", nOffset);
			logger.error("  length   {}", indexArray.length);
			throw new UnexpectedException("out of range");
		}

		var startIndex       = indexArray[indexArray.length - 1 - nOffset - nWeek];
		var stopIndexPlusOne = indexArray[indexArray.length - 1 - nOffset];

		// check against arrayLength
		Objects.checkFromToIndex(startIndex, stopIndexPlusOne, arrayLength);

		return new Index(startIndex, stopIndexPlusOne);
	}
	public Index getIndex() {
		return index;
	}

	public SubArrayObject<LocalDate> getDateArray(int nWeek, int nOffset) {
		var index = getIndex(nWeek, nOffset);
		return dateArray.subArray(index);
	}
}