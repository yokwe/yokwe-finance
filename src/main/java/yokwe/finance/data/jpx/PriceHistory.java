package yokwe.finance.data.jpx;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.StockPrice;
import yokwe.util.ToString;
import yokwe.util.UnexpectedException;
import yokwe.util.json.JSON.Ignore;
import yokwe.util.json.JSON.Optional;

public class PriceHistory {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static class Stock implements Comparable<Stock> {
		public static List<DailyValue> toPriceList(List<Stock> list) {
			return list.stream().map(o -> o.toPrice()).collect(Collectors.toList());
		}
		public static List<DailyValue> toVolumeList(List<Stock> list) {
			return list.stream().map(o -> o.toVolume()).collect(Collectors.toList());
		}

		public LocalDate  date;
		public BigDecimal open;
		public BigDecimal high;
		public BigDecimal low;
		public BigDecimal close;
		public long       volume;

		@Override
		public int compareTo(Stock that) {
			return this.date.compareTo(that.date);
		}

		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}

		public DailyValue toPrice() {
			return new DailyValue(date, close);
		}
		public DailyValue toVolume() {
			return new DailyValue(date, BigDecimal.valueOf(volume));
		}
	}

	public static class Fund implements Comparable<Fund> {
		public static List<DailyValue> toPriceList(List<Fund> list) {
			return list.stream().map(o -> o.toPrice()).collect(Collectors.toList());
		}
		public static List<DailyValue> toNAVList(List<Fund> list) {
			return list.stream().map(o -> o.toNAV()).collect(Collectors.toList());
		}

		public LocalDate  date;
		public BigDecimal price;
		public BigDecimal nav;

		@Override
		public int compareTo(Fund that) {
			return this.date.compareTo(that.date);
		}

		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}

		public DailyValue toPrice() {
			return new DailyValue(date, price);
		}
		public DailyValue toNAV() {
			return new DailyValue(date, nav);
		}
	}

	public static class Intra {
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

		public String   cputime;
		public Section1 section1;
		public int      status;
		public String   ver;

		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}
	}

	public static class Day {
		public static class Data {
			//
			String[][] A_HISTDAYL;

//	          [
//	            "2025/06/03",  date
//	            "842.0",       open
//	            "852.0",       high
//	            "830.0",       low
//	            "836.0",       close
//	            "112700",　　　number of trade share
//	            ""             ??
//	          ],

			public String DHP;
			public String DLP;
			public String DOP;
			public String DPG;
			public String DPP;
			public String DV;
			public String LOSH;
			public String MPFU;
			public String NAME;
			public String TTCODE;
			public String TTCODE2;
			public String ZXD;

			@Override
			public String toString() {
				return ToString.withFieldName(this);
			}
		}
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

		public String   cputime;
		public Section1 section1;
		public int      status;
		public String   ver;

		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}

		public List<StockPrice> toPriceHistory() {
			if (section1.data != null) {
				if (section1.data.size() == 1) {
					for(var e: section1.data.values()) {
						return toStockPriceList(e.A_HISTDAYL);
					}
				}
				logger.error("Unexpected section1.data");
				logger.error("  data  {}", section1.data.size());
				throw new UnexpectedException("Unexpected section1.data");
			} else {
				return new ArrayList<StockPrice>(0);
			}
		}
	}

	public static class Week {
		public static class Data {
			String[][] A_HISTWEEKL;
//	          [
//	            "2024/03/26",  date
//	            "1563.0",      open
//	            "2173.0",      high
//	            "1300.0",      low
//	            "2173.0",      close
//	            "11054650",    number of trade shares
//	            "44218600",    ??
//	            "0229",        ??
//	            "48500",       ??
//	            "1519700"      ??
//	          ],

			public String DHP;
			public String DLP;
			public String DOP;
			public String DPG;
			public String DPP;
			public String DV;
			public String LOSH;
			public String MPFU;
			public String NAME;
			public String TTCODE;
			public String TTCODE2;
			public String ZXD;

			@Override
			public String toString() {
				return ToString.withFieldName(this);
			}
		}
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

		public String   cputime;
		public Section1 section1;
		public int      status;
		public String   ver;

		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}

		public List<StockPrice> toPriceHistory() {
			if (section1.data != null) {
				if (section1.data.size() == 1) {
					for(var e: section1.data.values()) {
						return toStockPriceList(e.A_HISTWEEKL);
					}
				}
				logger.error("Unexpected section1.data");
				logger.error("  data  {}", section1.data.size());
				throw new UnexpectedException("Unexpected section1.data");
			} else {
				return new ArrayList<StockPrice>(0);
			}
		}
	}

	public static class Month {
		public static class Data {
			//
			String[][] A_HISTMONTHL;

//	          [
//	            "2025/06/03",  date
//	            "842.0",       open
//	            "852.0",       high
//	            "830.0",       low
//	            "836.0",       close
//	            "112700",　　　number of trade share
//	            ""             ??
//	          ],

			public String DHP;
			public String DLP;
			public String DOP;
			public String DPG;
			public String DPP;
			public String DV;
			public String LOSH;
			public String MPFU;
			public String NAME;
			public String TTCODE;
			public String TTCODE2;
			public String ZXD;

			@Override
			public String toString() {
				return ToString.withFieldName(this);
			}
		}
		public static class Section1 {
			public Map<String, Data>   data;
			public int                 hitcount;
			public int                 status;
			public String              type;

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

		public List<StockPrice> toPriceHistory() {
			if (section1.data != null) {
				if (section1.data.size() == 1) {
					for(var e: section1.data.values()) {
						return toStockPriceList(e.A_HISTMONTHL);
					}
				}
				logger.error("Unexpected section1.data");
				logger.error("  data  {}", section1.data.size());
				throw new UnexpectedException("Unexpected section1.data");
			} else {
				return new ArrayList<StockPrice>(0);
			}
		}
	}

	private static List<StockPrice> toStockPriceList(String[][] array) {
		var ret = new ArrayList<StockPrice>(array.length);

		BigDecimal lastOpen  = null;
		BigDecimal lastHigh  = null;
		BigDecimal lastLow   = null;
		BigDecimal lastClose = null;

		for(int i = 0; i < array.length; i++) {
			var e = array[i];

			try {
				var openString  = e[1];
				var highString  = e[2];
				var lowString   = e[3];
				var closeString = e[4];

				var date   = toLocalDate(e[0]);
				var open   = openString.isEmpty()  ? lastOpen  : new BigDecimal(openString);
				var high   = highString.isEmpty()  ? lastHigh  : new BigDecimal(highString).stripTrailingZeros();
				var low    = lowString.isEmpty()   ? lastLow   : new BigDecimal(lowString).stripTrailingZeros();
				var close  = closeString.isEmpty() ? lastClose : new BigDecimal(closeString).stripTrailingZeros();
				var volume = new BigDecimal(e[5]).longValue();

				if (open != null) {
					ret.add(new StockPrice(date, open, high, low, close, volume));

					lastOpen  = open;
					lastHigh  = high;
					lastLow   = low;
					lastClose = close;
				}
			} catch (NumberFormatException ex) {
				String exceptionName = ex.getClass().getSimpleName();
				logger.error("{} {}", exceptionName, ex.toString());
				logger.error("  {}  {}  {}  {}  {}  {}", e[0], e[1], e[2], e[3], e[4], e[5]);
				throw new UnexpectedException(exceptionName, ex);
			}
		}

		return ret;
	}
	private static LocalDate toLocalDate(String string) {
		return LocalDate.parse(string, DATE_FORMAT);
	}
	private static DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy/M/d");
}
