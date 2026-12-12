package yokwe.finance.data.jpx;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import yokwe.util.Makefile;
import yokwe.util.ToString;
import yokwe.util.UnexpectedException;
import yokwe.util.json.JSON.Ignore;
import yokwe.util.json.JSON.Optional;
import yokwe.util.update.UpdateBase;

public class UpdateStockTrade extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static Makefile MAKEFILE = Makefile.builder().
		input(StorageJPX.StockCodeName, StorageJPX.PriceHistoryIntraCSV).
		output(StorageJPX.StockTradeJPX).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	@Override
	public void update() {
		var codeNameList = StorageJPX.StockCodeName.getList();
		logger.info("codeNameList  {}", codeNameList.size());

		var stockTradeList = new ArrayList<StockTradeJPX>();

		for(var e: codeNameList) {
			var code = e.code;
			var name = e.name;

			var stockPriceList = StorageJPX.PriceHistoryIntraCSV.getList(code);
			if (stockPriceList.isEmpty()) {
				logger.info("stockPriceList is empty  {}  {}", code, name);
				continue;
			}

			long volume = 0;
			long value  = 0;
			var liquidityMap = new TreeMap<LocalDate, Integer>();

			for(var stockPrice: stockPriceList) {
				volume += stockPrice.volume;
				value  += stockPrice.volume * stockPrice.close.doubleValue();

				var date = stockPrice.date.toLocalDate();

				// count number of per-minutes entry per day
				liquidityMap.put(date, (liquidityMap.containsKey(date) ? liquidityMap.get(date) + 1 : 1));
			}

			var days = liquidityMap.size();

			BigDecimal liquidity;
			{
				var sum = liquidityMap.values().stream().mapToInt(o -> o).sum();
				liquidity = new BigDecimal(sum).divide(new BigDecimal(days), 2, RoundingMode.HALF_EVEN);
			}

			var dateFirst = liquidityMap.firstKey();
			var dateLast  = liquidityMap.lastKey();

			var stockTrade = new StockTradeJPX();
			stockTrade.stockCode  = code;
			stockTrade.dateFirst  = dateFirst;
			stockTrade.dateLast   = dateLast;
			stockTrade.days       = days;
			stockTrade.liquidity  = liquidity;
			stockTrade.volume     = volume / days;
			stockTrade.value      = value  / days;

			stockTradeList.add(stockTrade);
		}

		// calculate liquidity
		//   divide number of per-minutes entry per day by max value of them
		if (!stockTradeList.isEmpty()) {
			var max = stockTradeList.stream().map(o -> o.liquidity).max(BigDecimal::compareTo).get();
			logger.info("max liquidity  {}", max.stripTrailingZeros().toPlainString());
			for(var e: stockTradeList) {
				e.liquidity = e.liquidity.divide(max, 2, RoundingMode.HALF_EVEN);
			}
		}

		logger.info("save  {}  {}", stockTradeList.size(), StorageJPX.StockTradeJPX.getFile());
		StorageJPX.StockTradeJPX.save(stockTradeList);
	}

	public static LocalDate toLocalDate(String string) {
		return LocalDate.parse(string, DATE_FORMAT);
	}
	private static DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy/M/d");

	public static BigDecimal toBigDecimal(String string) {
		if (string.isEmpty()) {
			return BigDecimal.ZERO;
		}
		return new BigDecimal(string);
	}

	static class History implements Comparable<History> {
		public final LocalTime  time;    // "09:00",
		public final BigDecimal open;    // "430.0",
		public final BigDecimal close;   // "430.0",
		public final BigDecimal high;    // "430.5",
		public final BigDecimal low;     // "429.7",
		public final BigDecimal vwap;    // "430.0262",
		public final BigDecimal volume;  // "912740"

		public History(String time, String open, String close, String high, String low, String vwap, String volume) {
			this.time   = LocalTime.parse(time);
			this.open   = new BigDecimal(open);
			this.close  = new BigDecimal(close);
			this.high   = new BigDecimal(high);
			this.low    = new BigDecimal(low);
			this.vwap   = new BigDecimal(vwap);
			this.volume = new BigDecimal(volume);
		}

		public static History getInstance(String[] stringArray) {
			if (stringArray.length != 7) {
				logger.error("Unexpected stringArray");
				logger.error("  stringArray  {}", stringArray.length);
				for(var e: stringArray) {
					logger.info("  {}!", e);
				}
				throw new UnexpectedException("Unexpected stringArray");
			}
			return new History(stringArray[0], stringArray[1], stringArray[2], stringArray[3], stringArray[4], stringArray[5], stringArray[6]);
		}
		public static History getInstance(String string) {
			var stringArray = string.split(",");
			if (stringArray.length != 7) {
				logger.error("Unexpected string");
				logger.error("  string  {}!", string);
				throw new UnexpectedException("Unexpected stringArray");
			}
			return new History(stringArray[0], stringArray[1], stringArray[2], stringArray[3], stringArray[4], stringArray[5], stringArray[6]);
		}

		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}

		@Override
		public int compareTo(History that) {
			return this.time.compareTo(that.time);
		}
	}

	public static List<History> toHistoryList(String[][] stringArray) {
		var list = new ArrayList<History>();

		for(var e: stringArray) {
			list.add(History.getInstance(e));
		}

		Collections.sort(list);
		return list;
	}
	public static List<History> toHistoryList(String string) {
		var list = new ArrayList<History>();

		if (!string.isEmpty()) {
			for(var e: string.split("\\\\n")) {
				list.add(History.getInstance(e));
			}

			Collections.sort(list);
		}

		return list;
	}


	static class StockIntra {
		public static class Section1 {
			public Map<String, Data> data;
			public int               hitcount;
			public int               status;
			public String            type;

			@Override
			public String toString() {
				return ToString.withFieldName(this);
			}
		}

		public static class Data {
			//
	        public String DPG;          // "0058"

	        @Optional public String HISTMDATE1;   // "2026/08/28"
	        @Optional public String HISTMDATE2;   // "2026/08/27"
	        @Optional public String HISTMDATE3;   // "2026/08/26"
	        @Optional public String HISTMDATE4;   // "2026/08/25"
	        @Optional public String HISTMDATE5;   // "2026/08/24"
	        @Optional public String HISTMDATE6;   // "2026/08/21"
	        @Optional public String HISTMDATE7;   // "2026/08/20"
	        @Optional public String HISTMDATE8;   // "2026/08/19"
	        @Optional public String HISTMDATE9;   // "2026/08/18"
	        @Optional public String HISTMDATE10;  // "2026/08/17"

	        @Optional public String[][] HISTMIN1;
	        @Optional public String[][] HISTMIN2;
	        @Optional public String[][] HISTMIN3;
	        @Optional public String[][] HISTMIN4;
	        @Optional public String[][] HISTMIN5;
	        @Optional public String[][] HISTMIN6;
	        @Optional public String HISTMIN7;
	        @Optional public String HISTMIN8;
	        @Optional public String HISTMIN9;
	        @Optional public String HISTMIN10;
			@Ignore   public String HISTMIN11;

	        public String LOSH;     // "10"          売買単位
	        public String MPFU;     // "0.1"
	        public String NAME;     // "NFTOPIX"
	        public String PRP;      // "429.4"       前日終値
	        public String TTCODE;   // "1306/T"
	        public String TTCODE2;  // "1306"
	        public String TZ;       // "+09:00"
	        public String ZXD;      // "2026/08/28"  売買日付

			@Override
			public String toString() {
				return ToString.withFieldName(this);
			}
		}


		public String   cputime;
		public Section1 section1;
		public int      status;
		public String   ver;

		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}
	}
}
