package yokwe.finance.data.jpx;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import yokwe.finance.data.type.StockPriceDay;
import yokwe.finance.data.type.StockPriceIntra;
import yokwe.util.ToString;
import yokwe.util.UnexpectedException;
import yokwe.util.json.JSON.Ignore;
import yokwe.util.json.JSON.Optional;

public class JSONType {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static class Kessan {
		public static class Section0 {
			@Optional
			public String FLLN;     //"極洋",
			@Optional
			public String FLLNE;    // "KYOKUYO CO., LTD.",
			@Optional
			public String K_KUBUN;  // "1",
			@Optional
			public String TTCODE2;  // "1301",
			public int    hitcount; // 1

			@Override
			public String toString() {
				return ToString.withFieldName(this);
			}
		}
		public static class Section1 {
			@Optional
			public Data[] data;
			public int    hitcount; // 1

			@Override
			public String toString() {
				return ToString.withFieldName(this);
			}
		}
		public static class Data implements Comparable<Data> {
	        public String ALK_EDDATE_Y;    // 2023/03      年度末月
	        public String ALK_EDDATEM;     // 2023/03      当期期末月
	        //
	        public String ALK_CASHVAL;     // 1,196,230    現金等期末残高（百万円）
	        public String ALK_CPTL;        // 431,119      純資産（百万円）
	        public String ALK_CPTLPSTK;    // 3,751.95     1株当たり純資産（円）
	        public String ALK_DIVD;        // 154.00       1株当たり配当金（円）
	        public String ALK_DIVDH;       // 40.00        四半期末配当金（円）
	        public String ALK_EPS;         // 74.67        1株当たり当期純利益（円）
	        public String ALK_FINCCF;      // -18,068      財務キャッシュフロー（百万円）
	        public String ALK_FREECF;      // 152,557      営業+投資キャッシュフロー（百万円）
	        public String ALK_INVCF;       // 213,939      投資キャッシュフロー（百万円）
	        public String ALK_KIKAN2;      // 9            ？
	        public String ALK_KIKAN2E_CNV; // full-year    ？
	        public String ALK_KIKAN2_CNV;  // 通期         決算期
	        public String ALK_NETP;        // 8,719        当期純利益（百万円）
	        public String ALK_OPESALE;     // -            経常収益（百万円）
	        public String ALK_OPRT;        // -            ？
	        public String ALK_ORDP;        // 7,356        経常利益（百万円）
	        public String ALK_ORDSALE;     // 4.0          ？
	        public String ALK_ROE;         // 1.90         自己資本利益率
	        public String ALK_SALE;        // 183,292      経常収益（百万円）
	        public String ALK_SALECF;      // -61,382      営業キャッシュフロー（百万円）
	        public String ALK_TOTLASET;    // 7,184,070    純資産
	        public String ALS_SECC;        // 1            ？
	        public String ALS_SECCE_CNV;   // Consolidated ？
	        public String ALS_SECC_CNV;    // 連結         連単種別

			@Override
			public int compareTo(Data that) {
				int ret = this.ALK_EDDATE_Y.compareTo(that.ALK_EDDATE_Y);
				if (ret == 0) {
					ret = this.ALK_EDDATEM.compareTo(that.ALK_EDDATEM);
				}
				return ret;
			}
			@Override
			public String toString() {
				return ToString.withFieldName(this);
			}
		}

		public Section0 section0;
		public Section1 section1;

		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}

		public boolean isEmpty() {
			return section0.hitcount == 0 && section1.hitcount == 0;
		}
	}

	public static class StockDetail {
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

		public static class Index {
	        public String YEAR;     // "2024/09"
	        public String FY;       // "中間"
	        public String FYE;      // "Company / Interim"
	        public String EPS;      // "-"
	        public String CPTLPSTK; // "-"
	        public String ROE;      // "-"
	        public String PER;      // "-"
	        public String PBR;      // "-"
	        public String DIVD;     // "0.00"
	        public String KABU;     // "-"
		}

		public static class Data {
			@Ignore
			public String A_CALC027; // "-"
			@Ignore
	        public String A_CALC028; // "-"
			@Ignore
	        public String A_CALC029; // "-"
	        public String A_HISTDAYL; // "2023/09/06,3865.0,3920.0,3865.0,3915.0,20900,\n"
	        public String DHP;  // 高値 "4,120"
	        public String DHPT; // 高値 時刻 "09:00"
			@Ignore
	        public String DJ;   // 売買代金 "39,077,500"
	        public String DLP;  // 低値 "4,100"
	        public String DLPT; // 低値 時刻 "09:01"
	        public String DOP;  // 始値 "4,120"
	        public String DOPT; // 始値 時刻 "09:00"
	        public String DPP;  // 現在値 "4,105"
	        public String DPPT; // 現在値 時刻 "10:41"
	        public String DV;   // 売買高 "9,500"
			@Ignore
	        public String DYRP; // 前日比 パーセント "-0.72"
			@Ignore
	        public String DYWP; // 前日比 "-30"
			@Ignore
	        public String EXCC; // "T"
			@Ignore
	        public String EXDV; // "0000"
	        public String FLLN; // 名前 "極洋"
			@Ignore
	        public String FLLNE; // "KYOKUYO CO., LTD."
			@Ignore
	        public String FTRTS; // ""
	        public String ISIN; // "JP3257200000"
			@Ignore
	        public String JDMKCP; // "-"
			@Ignore
	        public String JDSHRK; // "-"
			@Ignore
	        public String JSEC; // sector33Code"0050"
	        public String LISS; // "ﾌﾟﾗｲﾑ"
			@Ignore
	        public String LISSE; // ""
	        public String LOSH; // 売買単位 "100"
	        public String MKCP; // 時価総額 "49,943,700,205.0"
			@Ignore
	        public String NAME; // "極　洋"
			@Ignore
	        public String NAMEE; // "KYOKUYO"
	        public String PRP; // 前日終値 "4,135"
			@Ignore
	        public String PRSS; // "C"
			@Ignore
	        public String PSTS; // ""
	        public String QAP;  // 売気配 "4,115"
	        public String QAPT; // 売気配 時刻"10:43"
	        public String QBP;  // 買気配 "4,105"
	        public String QBPT; // 買気配 時刻 "10:43"
	        public String SHRK; // 発行済株式数 "12,078,283"
	        public String TTCODE;  // "1301/T"
	        public String TTCODE2; // "1301"
	        public String YHPD; // 年初来高値 日付 "2024/09/24"
	        public String YHPR; // 年初来高値 "4,600"
	        public String YLPD; // 年初来安値 日付 "2024/08/05"
	        public String YLPR; // 年初来安値 "3,400"
	        public String ZXD;  // 売買日付 "2025/02/28"
			@Ignore
	        public int    DYWP_FLG; // -1
			@Ignore
	        public int    DYRP_FLG; // -1
			@Ignore
	        public int    A_CALC029_FLG; // 0
			@Ignore
	        public String EXDV_CNV; // ""
			@Ignore
	        public String EXDVE_CNV; // ""
			@Ignore
	        public Index[] INDEX_INFOMATION; // 0
	        public String JSEC_CNV;  // sector33 日本顔 "水産・農林業"
			@Ignore
	        public String JSECE_CNV; // sector33 英語 "Fishery, Agriculture & Forestry"
			@Ignore
	        public String PSTSE; // ""
	        public String LISS_CNV; // "プライム"
			@Ignore
	        public String LISSE_CNV; // "Prime"

			@Override
			public String toString() {
				return ToString.withFieldName(this);
			}
		}

		public String   cputime;
		public Section1 section1;
		public int      status;
		public String   ver;
		@Ignore
		public Object   urlparam;

		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}
	}

	public static class StockList {
		public static class Data {
	        public String BICD;      // "1301"
	        public String DPP;       // 現在値 "4,110"
	        public String DPPT;      // 売買時刻 "15:30"
	        public String DV;        // 出来高 1000株 "31.8"
	        @Ignore
	        public String DYRP;      // 前日比パーセント "+0.12"
	        @Ignore
	        public String DYWP;      // 前日比 "+5"
	        @Ignore
	        public String EXDV;      // "0000"
	        public String FLLN;      // 名前 "極洋"
	        @Ignore
	        public String FLLNE;     // 名前英語 "KYOKUYO CO., LTD."
	        @Ignore
	        public String JSEC;      // sector33Code "50"
	        public String LISS;      // "ﾌﾟﾗｲﾑ"
	        @Ignore
	        public String LISSE;     // "Prime"
	        @Ignore
	        public String PSTS;      // ""
	        @Ignore
	        public String TTCODE;    // "1301/T"
	        @Ignore
	        public String TTCODE2;   // "1301"
	        public String ZXD;       // 売買日付 "2025/02/26"
	        @Ignore
	        public int    line_no;   // レコード番号 1
	        @Ignore
	        public String JSEC_CNV;  // sector33 "水産・農林業"
	        @Ignore
	        public String JSECE_CNV; // sector33英語 "Fishery, Agriculture & Forestry"
	        @Ignore
	        public int    DYWP_FLG;  // 1
	        @Ignore
	        public int    DYRP_FLG;  // 1
	        @Ignore
	        public String LISS_CNV;  // 市場 "プライム"
	        @Ignore
	        public String LISSE_CNV; // 市場英語 "Prime"
	        @Ignore
	        public String EXDV_CNV;  // ""
	        @Ignore
	        public String EXDVE_CNV; // ""
	        @Ignore
	        public String PSTSE;     // ""
	        public String ROE;       // "11.1"
	        public String PER;       // "7.48"
	        public String PBR;       // "0.83"
		}

		public static class Section1 {
			public int    currentpage;
			public Data[] data;
			public int    hitcount;
			public int    pagecount;
			public int    recordcount;
			public int    status;
			public String type;
		}

		public String   cputime;
		public Section1 section1;
		public int      status;
		public String   ver;
		@Ignore
		public Object   urlparam;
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

		public List<StockPriceIntra> toStockPriceIntraList() {
			if (section1.data != null) {
				if (section1.data.size() == 1) {
					var data = section1.data.values().stream().findFirst().get();

					var histList = new ArrayList<History>();

					if (!data.HISTMDATE1.isEmpty()) {
						var date = toLocalDate(data.HISTMDATE1);
						var hist = data.HISTMIN1;

						var list = toHistoryList(date, hist);
						histList.addAll(list);
					}
					if (!data.HISTMDATE2.isEmpty()) {
						var date = toLocalDate(data.HISTMDATE2);
						var hist = data.HISTMIN2;

						var list = toHistoryList(date, hist);
						histList.addAll(list);
					}
					if (!data.HISTMDATE3.isEmpty()) {
						var date = toLocalDate(data.HISTMDATE3);
						var hist = data.HISTMIN3;

						var list = toHistoryList(date, hist);
						histList.addAll(list);
					}
					if (!data.HISTMDATE4.isEmpty()) {
						var date = toLocalDate(data.HISTMDATE4);
						var hist = data.HISTMIN4;

						var list = toHistoryList(date, hist);
						histList.addAll(list);
					}
					if (!data.HISTMDATE5.isEmpty()) {
						var date = toLocalDate(data.HISTMDATE5);
						var hist = data.HISTMIN5;

						var list = toHistoryList(date, hist);
						histList.addAll(list);
					}
					if (!data.HISTMDATE6.isEmpty()) {
						var date = toLocalDate(data.HISTMDATE6);
						var hist = data.HISTMIN6;

						var list = toHistoryList(date, hist);
						histList.addAll(list);
					}
					//
					if (!data.HISTMDATE7.isEmpty()) {
						var date = toLocalDate(data.HISTMDATE7);
						var hist = data.HISTMIN7;

						var list = toHistoryList(date, hist);
						histList.addAll(list);
					}
					if (!data.HISTMDATE8.isEmpty()) {
						var date = toLocalDate(data.HISTMDATE8);
						var hist = data.HISTMIN8;

						var list = toHistoryList(date, hist);
						histList.addAll(list);
					}
					if (!data.HISTMDATE9.isEmpty()) {
						var date = toLocalDate(data.HISTMDATE9);
						var hist = data.HISTMIN9;

						var list = toHistoryList(date, hist);
						histList.addAll(list);
					}
					if (!data.HISTMDATE10.isEmpty()) {
						var date = toLocalDate(data.HISTMDATE10);
						var hist = data.HISTMIN10;

						var list = toHistoryList(date, hist);
						histList.addAll(list);
					}

					var ret = new ArrayList<StockPriceIntra>(histList.size());
					for(var e: histList) {
						ret.add(new StockPriceIntra(e.dateTime, e.open, e.high, e.low, e.close, e.volume));
					}
					Collections.sort(ret);

					return ret;
				}
				logger.error("Unexpected section1.data");
				logger.error("  data  {}", section1.data.size());
				throw new UnexpectedException("Unexpected section1.data");
			} else {
				return new ArrayList<StockPriceIntra>(0);
			}
		}

		static class History implements Comparable<History> {
			public final LocalDateTime dateTime;
			public final BigDecimal    open;    // "430.0",
			public final BigDecimal    close;   // "430.0",
			public final BigDecimal    high;    // "430.5",
			public final BigDecimal    low;     // "429.7",
			public final BigDecimal    vwap;    // "430.0262",
			public final long          volume;  // "912740"

			public History(LocalDate date, String time, String open, String close, String high, String low, String vwap, String volume) {
				this.dateTime = LocalDateTime.of(date, LocalTime.parse(time));
				this.open     = new BigDecimal(open);
				this.close    = new BigDecimal(close);
				this.high     = new BigDecimal(high);
				this.low      = new BigDecimal(low);
				this.vwap     = new BigDecimal(vwap);
				this.volume   = Long.valueOf(volume);
			}

			public static History getInstance(LocalDate date, String[] stringArray) {
				if (stringArray.length != 7) {
					logger.error("Unexpected stringArray");
					logger.error("  stringArray  {}", stringArray.length);
					for(var e: stringArray) {
						logger.info("  {}!", e);
					}
					throw new UnexpectedException("Unexpected stringArray");
				}
				return new History(date, stringArray[0], stringArray[1], stringArray[2], stringArray[3], stringArray[4], stringArray[5], stringArray[6]);
			}
			public static History getInstance(LocalDate date, String string) {
				var stringArray = string.split(",");
				if (stringArray.length != 7) {
					logger.error("Unexpected string");
					logger.error("  string  {}!", string);
					throw new UnexpectedException("Unexpected stringArray");
				}
				return new History(date, stringArray[0], stringArray[1], stringArray[2], stringArray[3], stringArray[4], stringArray[5], stringArray[6]);
			}

			@Override
			public String toString() {
				return ToString.withFieldName(this);
			}

			@Override
			public int compareTo(History that) {
				return this.dateTime.compareTo(that.dateTime);
			}
		}
		private static List<History> toHistoryList(LocalDate date, String[][] stringArray) {
			var list = new ArrayList<History>(stringArray.length);

			for(var e: stringArray) {
				list.add(History.getInstance(date, e));
			}

			Collections.sort(list);
			return list;
		}
		private static List<History> toHistoryList(LocalDate date, String string) {
			var list = new ArrayList<History>();

			if (!string.isEmpty()) {
				var stringArray = string.split("\\\\n");
				list.ensureCapacity(stringArray.length);

				for(var e: stringArray) {
					list.add(History.getInstance(date, e));
				}

				Collections.sort(list);
			}

			return list;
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

		public List<StockPriceDay> toStockPriceList() {
			if (section1.data != null) {
				if (section1.data.size() == 1) {
					var data = section1.data.values().stream().findFirst().get();
					return JSONType.toStockPriceList(data.A_HISTDAYL);
				}
				logger.error("Unexpected section1.data");
				logger.error("  data  {}", section1.data.size());
				throw new UnexpectedException("Unexpected section1.data");
			} else {
				return new ArrayList<StockPriceDay>(0);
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

		public List<StockPriceDay> toStockPriceList() {
			if (section1.data != null) {
				if (section1.data.size() == 1) {
					var data = section1.data.values().stream().findFirst().get();
					return JSONType.toStockPriceList(data.A_HISTWEEKL);
				}
				logger.error("Unexpected section1.data");
				logger.error("  data  {}", section1.data.size());
				throw new UnexpectedException("Unexpected section1.data");
			} else {
				return new ArrayList<StockPriceDay>(0);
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

		public List<StockPriceDay> toStockPriceList() {
			if (section1.data != null) {
				if (section1.data.size() == 1) {
					var data = section1.data.values().stream().findFirst().get();
					return JSONType.toStockPriceList(data.A_HISTMONTHL);
				}
				logger.error("Unexpected section1.data");
				logger.error("  data  {}", section1.data.size());
				throw new UnexpectedException("Unexpected section1.data");
			} else {
				return new ArrayList<StockPriceDay>(0);
			}
		}
	}

	private static List<StockPriceDay> toStockPriceList(String[][] array) {
		var ret = new ArrayList<StockPriceDay>(array.length);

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
					ret.add(new StockPriceDay(date, open, high, low, close, volume));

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
