package yokwe.finance.data.provider.jpx;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import yokwe.finance.data.type.DailyValue;
import yokwe.finance.data.type.OHLCV;
import yokwe.util.ToString;
import yokwe.util.UnexpectedException;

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
			public Map<String, Data>   data;
			public int    hitcount;
			public int    status;
			public String type;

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

		public List<OHLCV> toPriceHistory() {
			if (section1.data != null) {
				if (section1.data.size() == 1) {
					for(var e: section1.data.values()) {
						return toOHLCVList(e.A_HISTDAYL);
					}
				}
				logger.error("Unexpected section1.data");
				logger.error("  data  {}", section1.data.size());
				throw new UnexpectedException("Unexpected section1.data");
			} else {
				return new ArrayList<OHLCV>(0);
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
			public Map<String, Data>   data;
			public int    hitcount;
			public int    status;
			public String type;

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

		public List<OHLCV> toPriceHistory() {
			if (section1.data != null) {
				if (section1.data.size() == 1) {
					for(var e: section1.data.values()) {
						return toOHLCVList(e.A_HISTWEEKL);
					}
				}
				logger.error("Unexpected section1.data");
				logger.error("  data  {}", section1.data.size());
				throw new UnexpectedException("Unexpected section1.data");
			} else {
				return new ArrayList<OHLCV>(0);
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
			public int    hitcount;
			public int    status;
			public String type;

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

		public List<OHLCV> toPriceHistory() {
			if (section1.data != null) {
				if (section1.data.size() == 1) {
					for(var e: section1.data.values()) {
						return toOHLCVList(e.A_HISTMONTHL);
					}
				}
				logger.error("Unexpected section1.data");
				logger.error("  data  {}", section1.data.size());
				throw new UnexpectedException("Unexpected section1.data");
			} else {
				return new ArrayList<OHLCV>(0);
			}
		}
	}

	private static List<OHLCV> toOHLCVList(String[][] array) {
		var ret = new ArrayList<OHLCV>(array.length);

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
					ret.add(new OHLCV(date, open, high, low, close, volume));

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
