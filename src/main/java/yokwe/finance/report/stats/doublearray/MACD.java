package yokwe.finance.report.stats.doublearray;

import java.util.stream.Collectors;

import yokwe.finance.data.jpx.StorageJPX;
import yokwe.finance.data.type.DailyValue;
import yokwe.util.UnexpectedException;

public class MACD implements ToDoubleFromDoubleArray {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static final int    PERIOD_A      = 26;
	public static final int    PERIOD_B      = 12;
	public static final int    PERIOD_SIGNAL = 9;

	public MACD() {
		this(PERIOD_A, PERIOD_B, PERIOD_SIGNAL);
	}

	public MACD(int periodA, int periodB, int periodSignal) {
		emaA   = EMA.fromDays(periodA);
		emaB   = EMA.fromDays(periodB);
		signal = new SMA(periodSignal);
	}

	private EMA emaA;
	private EMA emaB;
	private SMA signal;

	private double lastValue     = Double.NaN;
	private double lastSignal    = Double.NaN;
	private double lastHistogram = Double.NaN;

	public double getValue() {
		return lastValue;
	}
	public double getSignal() {
		return lastSignal;
	}
	public double getHistogram() {
		return lastHistogram;
	}


	@Override
	public double getAsDouble() {
		return getValue();
	}
	@Override
	public void accept(double value) {
		// sanity check
		if (Double.isInfinite(value)) {
			logger.error("value is infinite");
			logger.error("  value {}", Double.toString(value));
			throw new UnexpectedException("value is infinite");
		}

		emaA.accept(value);
		emaB.accept(value);
		lastValue = emaB.getAsDouble() - emaA.getAsDouble();

		signal.applyAsDouble(lastValue);
		lastSignal = signal.getAsDouble();

		lastHistogram = lastValue - lastSignal;
	}

	private static void test() {
		var stockCode = "28400";

		var stockName = StorageJPX.StockInfoJPX.getList().stream().filter(o -> o.stockCode.equals(stockCode)).map(o -> o.name).findAny().get();
		logger.info("{}  {}", stockCode, stockName);
		var priceList = StorageJPX.PriceHistoryDayCSV.getList(stockCode).stream().map(o -> new DailyValue(o.date, o.close)).collect(Collectors.toList());
		var stopDate  = priceList.getLast().date;
		var startDate = stopDate.minusYears(1).plusDays(1);
		priceList.removeIf(o -> o.date.isBefore(startDate));

		logger.info("date  {}  {}", priceList.getFirst().date, priceList.getLast().date);

		var array = priceList.stream().mapToDouble(o -> o.value.doubleValue()).toArray();
		var doubleArray = new DoubleArray(array);

		var macd = doubleArray.macd();
		logger.info("macd      {}", String.format("%.2f", macd.getValue()));
		logger.info("signal    {}", String.format("%.2f", macd.getSignal()));
		logger.info("histogram {}", String.format("%.2f", macd.getHistogram()));

		logger.info("rsi       {}", String.format("%.2f", doubleArray.rsiWilder(14)));
		logger.info("rsi       {}", String.format("%.2f", doubleArray.rsiCutler(14)));

	}

	public static void main(String[] args) {
		logger.info("START");
		test();
		logger.info("STOP");
	}
}
