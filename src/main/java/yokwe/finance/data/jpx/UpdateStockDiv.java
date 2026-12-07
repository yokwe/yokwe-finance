package yokwe.finance.data.jpx;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Map;
import java.util.stream.Collectors;

import yokwe.finance.data.type.DailyValue;
import yokwe.util.Makefile;
import yokwe.util.ToString;
import yokwe.util.UnexpectedException;
import yokwe.util.json.JSON;
import yokwe.util.json.JSON.Optional;
import yokwe.util.update.UpdateBase;

public class UpdateStockDiv extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static Makefile MAKEFILE = Makefile.builder().
		input(StorageJPX.KessanJSON).
		output(StorageJPX.StockDiv).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	@Override
	public void update() {
		var stockCodeList = UpdateKessanJSON.getJSONFileList().stream().map(o -> o.getName().replace(".json", "")).toList();
		StorageJPX.StockDiv.deleteUnknownFile(stockCodeList, false);

		int count     = 0;
		int countSkip = 0;
		for(var stockCode: stockCodeList) {
			if ((++count % 1000) == 1) {
				logger.info("{}  /  {}", count, stockCodeList.size());
			}
//			logger.info("{}  /  {}  {}", ++count, stockListSize, stock.stockCode);
			var string = StorageJPX.KessanJSON.load(stockCode);
			// sanity check
			if (string.contains("<html>")) {
				logger.error("Unexpected string");
				logger.error("  stockCode  {}", stockCode);
				throw new UnexpectedException("Unexpected string");
			}

			Map<LocalDate, BigDecimal> map = StorageJPX.StockDiv.getList(stockCode).stream().collect(Collectors.toMap(o -> o.date, o -> o.value));

			var kessan = JSON.unmarshal(Kessan.class, string);
			if (kessan.isEmpty()) {
				countSkip++;
			} else {
				for(var e: kessan.section1.data) {
					if (e.ALK_DIVDH.equals("-")) {
						continue;
					}
					//
					var date     = toLocalDate(e.ALK_EDDATEM);
					var newValue = new BigDecimal(e.ALK_DIVDH.replaceAll(",", ""));
					var oldValue = map.put(date, newValue);
					if (oldValue == null) {
						// new
					} else {
						// old
						if (oldValue.compareTo(newValue) == 0) {
							// same value
						} else {
							// not same value
							logger.warn("value changed  {}  {}  {}  {}", date, oldValue, newValue, stockCode);
						}
					}
				}
			}
			{
				var list = map.entrySet().stream().map(o -> new DailyValue(o.getKey(), o.getValue())).collect(Collectors.toList());
//				logger.info("save  {}  {}", list.size(), StorageJPX.StockDivJPX.getPath(stockCode));
				StorageJPX.StockDiv.save(stockCode, list);
			}
		}

		logger.info("countSkip   {}", countSkip);
		logger.info("count       {}", count);

		// touch file
		StorageJPX.StockDiv.touch();
	}
	private LocalDate toLocalDate(String string) {
		String[] token = string.split("/");
		if (token.length == 2) {
			int yyyy = Integer.valueOf(token[0]);
			int mm   = Integer.valueOf(token[1]);
			var date = LocalDate.of(yyyy, mm, 1);
			return date.with(TemporalAdjusters.lastDayOfMonth());
		}
		logger.error("Unexpected string");
		logger.error("  {}!", string);
		throw new UnexpectedException("Unexpected string");
	}


	static class Kessan {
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
}
