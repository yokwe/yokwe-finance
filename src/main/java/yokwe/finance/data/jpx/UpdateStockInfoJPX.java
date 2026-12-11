package yokwe.finance.data.jpx;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import yokwe.finance.data.type.StockCodeJP;
import yokwe.finance.data.type.StockInfoJP;
import yokwe.finance.data.type.StockInfoJP.Type;
import yokwe.util.FileUtil;
import yokwe.util.Makefile;
import yokwe.util.StringUtil;
import yokwe.util.ToString;
import yokwe.util.UnexpectedException;
import yokwe.util.json.JSON;
import yokwe.util.json.JSON.Ignore;
import yokwe.util.update.UpdateBase;

public class UpdateStockInfoJPX extends UpdateBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static Makefile MAKEFILE = Makefile.builder().
		input(StorageJPX.StockCodeName, StorageJPX.StockDetailJSON, StorageJPX.StockTradeJPX, StorageJPX.ETF, StorageJPX.ETN, StorageJPX.Infra, StorageJPX.REIT).
		output(StorageJPX.StockInfoJPX).
		build();

	public static void main(String[] args) {
		callUpdate();
	}

	@Override
	public void update() {
		var codeList = StorageJPX.StockCodeName.getList().stream().map(o -> o.code).collect(Collectors.toList());

		var stockTradeMap = StorageJPX.StockTradeJPX.getList().stream().collect(Collectors.toMap(o -> o.stockCode, Function.identity()));

		var list = new ArrayList<StockInfoJPX>();
		// build list from jsonFileList
		for(var code: codeList) {
			var file = StorageJPX.StockDetailJSON.getFile(code);
			var string = FileUtil.read().file(file);
			var stockDetail = JSON.unmarshal(StockDetail.class, string);
			if (stockDetail.section1 == null || stockDetail.section1.data == null) {
				continue;
			}
			for(var e: stockDetail.section1.data.values()) {
				// skip Tokyo Pro Markets
				if (e.LISS_CNV.equals("TPM")) {
					continue;
				}
				// skip if no history price  -- before inception date
				if (e.A_HISTDAYL.isEmpty()) {
					continue;
				}

				var stockCode = StockCodeJP.toStockCode5(e.TTCODE.replace("/T", ""));
				var isinCode  = e.ISIN;
				var name      = StringUtil.toFullWidth(e.FLLN).replace("　　", "　");

				var type = typeMap.get(stockCode);
				if (type == null) {
					type = typeMap.get(e.LISS_CNV);
				}
				if (type == null) {
					logger.error("Unexpected type");
					logger.error("  stockCode  {}", stockCode);
					logger.error("  LISS_CNV   {}", e.LISS_CNV);
					throw new UnexpectedException("Unexpected type");
				}
				var tradeUnit = (int)toLong(e.LOSH);

				var date      = toLocalDate(e.ZXD);
				var volume    = toLong(e.DV);			// DV
				var issued    = toLong(e.SHRK);		    // SHRK
				var previous  = toBigDecimal(e.PRP);	// PRP  -- previous close

				var stockTrade = stockTradeMap.get(stockCode);
				if (stockTrade == null) {
					logger.error("Unexpected stockCode");
					logger.error("  {}!", stockCode);
					throw new UnexpectedException("Unexpected stockCode");
				}
				var liquidity = stockTrade.liquidity;


				list.add(new StockInfoJPX(stockCode, isinCode, type, tradeUnit, date, volume, issued, previous, liquidity, name));
			}
		}

		// sanity check
		checkDuplicateKey(list, o -> o.stockCode);
		checkDuplicateKey(list, o -> o.isinCode);

		save(list, StorageJPX.StockInfoJPX); // use save for make
	}


	private static final Map<String, Type> typeMap = new HashMap<>();
	//                       code
	static {
		StorageJPX.ETF.  getList().stream().forEach(o -> typeMap.put(o.code, StockInfoJP.Type.ETF));
		StorageJPX.ETN.  getList().stream().forEach(o -> typeMap.put(o.code, StockInfoJP.Type.ETN));
		StorageJPX.Infra.getList().stream().forEach(o -> typeMap.put(o.code, StockInfoJP.Type.INFRA));
		StorageJPX.REIT. getList().stream().forEach(o -> typeMap.put(o.code, StockInfoJP.Type.REIT));
		typeMap.put("83010", Type.CERTIFICATE); // 日本銀行
		typeMap.put("84210", Type.CERTIFICATE); // 信金中央金庫

		typeMap.put("グロース",           Type.STOCK);
		typeMap.put("プライム",           Type.STOCK);
		typeMap.put("スタンダード",       Type.STOCK);
		typeMap.put("外国株グロース",     Type.STOCK);
		typeMap.put("外国株プライム",     Type.STOCK);
		typeMap.put("外国株スタンダード", Type.STOCK);
	}

	private static LocalDate toLocalDate(String string) {
		return string.equals("") ? ZERO_DATE : LocalDate.parse(string.replace("/", "-"));
	}
	private static BigDecimal toBigDecimal(String string) {
		return (string.equals("-") || string.isEmpty()) ? BigDecimal.ZERO : new BigDecimal(string.replace(",", ""));
	}
	private static long toLong(String string) {
		return string.equals("-") ? 0 : Long.valueOf(string.replace(",", ""));
	}
	private static final LocalDate ZERO_DATE = LocalDate.of(2000, 1, 1);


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
}
