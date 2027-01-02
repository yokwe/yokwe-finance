package yokwe.finance.report.stats.list;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.report.stats.list.operator.RSI_Wilder;
import yokwe.finance.stock.jp.StorageStockJP;
import yokwe.util.UnexpectedException;

public class StatsPriceDiv {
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


	public final String         code;
	public final DateList       dateList;
	public final DoubleList     priceList;
	public final IntList        weekList;
	public final DailyValueList divList;


	public StatsPriceDiv(String code, List<DailyValue> priceList_, List<DailyValue> divList_) {
		var list = new ArrayList<>(priceList_);
		// add dummy data for toDate
		list.add(new DailyValue(list.getLast().date.plusDays(1), BigDecimal.ONE.negate()));

		this.code      = code;
		this.dateList  = new DateList(list.stream().map(o -> o.date).collect(Collectors.toList()));
		this.priceList = new DoubleList(list.stream().map(o -> Double.valueOf(o.value.doubleValue())).collect(Collectors.toList()));

		this.divList   = new DailyValueList(divList_);
		this.weekList  = new IntList(weekList(dateList));
	}

	@Override
	public String toString() {
		var n = month();
		var y = n / MONTH_PER_YEAR;
		var m = n % MONTH_PER_YEAR;

		if (week() == 0) {
			return "{%d.%02d []}".formatted(y, m);
		} else {
//			return "{%d.%02d [%s .. %s]}".formatted(y, m, dateList.getFirst(), dateList.getLast());
			return "{%d.%02d [%s .. %s)}".formatted(y, m, dateList.get(weekList.getFirst()), dateList.get(weekList.getLast()));
		}
	}


	public boolean contains(Range range) {
		int nWeek   = toWeek(range.duration());
		int nOffset = toWeek(range.offset());

		var fromIndex = week() - 1 - nOffset - nWeek;
		var toIndex   = week() - 1 - nOffset;

		return 0 <= fromIndex && toIndex <= week();
	}

	public IndexRange toWeekIndexRange(Range range) {
		int nWeek   = toWeek(range.duration());
		int nOffset = toWeek(range.offset());

		var fromIndex = week() - 1 - nOffset - nWeek;
		var toIndex   = week() - 1 - nOffset;

		return new IndexRange(fromIndex, toIndex);
	}
	public IndexRange toDateIndexRange(Range range) {
		var weekIndexRange = toWeekIndexRange(range);
		// sanity check
		if (weekList.size() < weekIndexRange.toIndex()) {
			logger.error("Unexpected value");
			logger.error("  {}", code);
			logger.error("  {}", weekIndexRange);
			logger.error("  {}", weekList.size());
			throw new UnexpectedException("Unexpected value");
		}
		var fromIndex = weekList.get(weekIndexRange.fromIndex());
		var toIndex   = weekList.get(weekIndexRange.toIndex());
		return new IndexRange(fromIndex, toIndex);
	}

	public DateList dateList(Range range) {
		var indexRange = toDateIndexRange(range);
		return dateList.subList(indexRange);
	}
	public DoubleList priceList(Range range) {
		var indexRange = toDateIndexRange(range);
		return priceList.subList(indexRange);
	}

	public List<DailyValue> divList(Range range) {
		var dateList = contains(range) ? dateList(range) : this.dateList;
		return divList.stream().filter(o -> !o.date.isBefore(dateList.getFirst()) && o.date.isBefore(dateList.getLast())).toList();
	}
	public BigDecimal divValue(Range range) {
		var list = divList(range);
		return list.stream().map(o -> o.value).reduce(BigDecimal.ZERO, BigDecimal::add);
	}
	public int divCount(Range range) {
		var list = divList(range);
		return list.size();
	}


	private static List<Integer> weekList(DateList dateList) {
		var list = new ArrayList<Integer>(0);

		final int dateListSize = dateList.size();
		if (14 <= dateListSize) {
			list.ensureCapacity(dateListSize / 5); // 5 days a week

			var lastDate = dateList.getLast();
			int lastWeekNumber = -1;

//			logger.info("lastDate  {}", lastDate);

			for(int i = 1; i < dateListSize; i++) {
				var date = dateList.get(i);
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
		}
		if (false) {
			var listSize = list.size();
			var delta    = Math.min(3, listSize);
			logger.info("listSize  {}", listSize);
			for(int i = 0; i < delta; i++) {
				var index = list.get(i);
				logger.info("list  {}", "%3d %4d  %s".formatted(i, index, dateList.get(index)));
			}
			for(int i = listSize - delta; i < listSize; i++) {
				var index = list.get(i);
				logger.info("list  {}", "%3d %4d  %s".formatted(i, index, dateList.get(index)));
			}
		}

		return list;
	}

	public int week() {
		return weekList.size();
	}
	public int month() {
		return toMonth(week());
	}
	public boolean isEmpty() {
		return week() == 0;
	}


	public IntStream weekStream(Range range) {
		var indexRange = toWeekIndexRange(range);
		return weekList.subList(indexRange).stream();
	}
	public Iterator<Integer>  weekIterator(Range range) {
		return weekStream(range).iterator();
	}
	public DateList dateWeekList(Range range) {
		var array = weekStream(range).mapToObj(o -> dateList.get(o)).toArray(LocalDate[]::new);
		return new DateList(array);
	}
	public DoubleList priceWeekList(Range range) {
		var array = weekStream(range).mapToDouble(o -> priceList.get(o)).toArray();
		return new DoubleList(array);
	}



	public static void main(String[] args) {
		logger.info("START");
		test();
		logger.info("STOP");
	}
	private static void test() {
		var stockCode = "14760";

		var stockInfo = StorageStockJP.StockInfoJP.getList().stream().filter(o -> o.stockCode.equals(stockCode)).findAny().get();
		var isinCode = stockInfo.isinCode;
		var name     = stockInfo.name;

		logger.info("{}  {}  {}", stockCode, isinCode, name);

		var priceList_ = StorageStockJP.StockPrice.getList(stockCode).stream().map(o -> new DailyValue(o.date, o.price)).collect(Collectors.toList());
		var divList_   = StorageStockJP.StockDiv.getList(stockCode);

//		priceList_.removeIf(o -> o.date.isAfter(LocalDate.of(2026, 12, 17)));


		var stats = new StatsPriceDiv(stockCode, priceList_, divList_);
		logger.info("stats  {}", stats);
		logger.info("dateList   {}  {}  {}", stats.dateList.size(), stats.dateList.getFirst(), stats.dateList.getLast());
		logger.info("weekList   {}  {}  {}", stats.weekList.size(), stats.weekList.getFirst(), stats.weekList.getLast());
		logger.info("priceList  {}", stats.priceList.size());
		logger.info("----");

		var range = new Range(12, 0);
		var dateList  = stats.dateList(range);
		var priceList = stats.priceList(range);
		var divCount  = stats.divCount(range);
		var divValue  = stats.divValue(range);

		logger.info("dateList   {}  {}  {}", dateList.size(), dateList.getFirst(), dateList.getLast());
		logger.info("count      {}", priceList.size());
		logger.info("sum        {}", priceList.stream().sum());
		logger.info("div        {}  {}", divCount, divValue);

		logger.info("rsi        {}", String.format("%.2f", new RSI_Wilder(14).reduce(priceList)));
		logger.info("rsi        {}", String.format("%.2f", new RSI_Wilder(7).reduce(priceList)));
		logger.info("rsi        {}", String.format("%.2f", new RSI_Wilder(14).reduce(priceList)));

	}

}
