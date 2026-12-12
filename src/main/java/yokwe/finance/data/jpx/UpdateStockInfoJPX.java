package yokwe.finance.data.jpx;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import yokwe.finance.data.jpx.JSONType.StockDetail;
import yokwe.finance.data.type.StockCodeJP;
import yokwe.finance.data.type.StockInfoJP;
import yokwe.finance.data.type.StockInfoJP.Type;
import yokwe.util.FileUtil;
import yokwe.util.Makefile;
import yokwe.util.StringUtil;
import yokwe.util.UnexpectedException;
import yokwe.util.json.JSON;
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
}
