package yokwe.finance.trade;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import yokwe.finance.data.provider.jita.StorageJITA;
import yokwe.finance.data.provider.jpx.StorageJPX;
import yokwe.finance.data.stock.us.StorageStockUS;
import yokwe.finance.trade.type.Currency;
import yokwe.finance.trade.type.Trade;
import yokwe.util.StringUtil;
import yokwe.util.UnexpectedException;

public abstract class ConverterBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	private static final List<Trade> EMPTY_LIST = Collections.unmodifiableList(new ArrayList<Trade>());

	final Pattern pat;

	protected ConverterBase(String string) {
		pat = Pattern.compile(string);
	}

	public List<Trade> convert(Path path) {
		if (accept(path)) {
			var list = process(path);
			return Trade.normalize(list);
		} else {
			return EMPTY_LIST;
		}
	}

	private boolean accept(Path path) {
		var filename = path.getFileName().toString();
		return pat.matcher(filename).matches();
	}

	protected abstract List<Trade> process(Path path);


	//
	// LocalDate
	//
	public static LocalDate toLocalDate(String string) {
		if (string.equals("-")) {
			return NO_DATE;
		}

		if (DATE_PAT_RAKUTEN.matcher(string).matches()) {
			return LocalDate.parse(string, DATE_FORMAT_RAKUTEN);
		}
		if (DATE_PAT_NIKKO.matcher(string).matches()) {
			return LocalDate.parse(string, DATE_FORMAT_NIKKO);
		}

		logger.error("Unexpeced string");
		logger.error("  string  {}!", string);
		throw new UnexpectedException("Unexpeced string");
	}
	private static final LocalDate  NO_DATE  = LocalDate.of(1900, 1, 1);

	private static final Pattern           DATE_PAT_RAKUTEN    = Pattern.compile("2[0-9]{3}/[0-9]{1,2}/[0-9]{1,2}");
	private static final DateTimeFormatter DATE_FORMAT_RAKUTEN = DateTimeFormatter.ofPattern("yyyy/M/d");

	private static final Pattern           DATE_PAT_NIKKO    = Pattern.compile("[0-9][0-9]/[0-9]{2}/[0-9]{2}");
	private static final DateTimeFormatter DATE_FORMAT_NIKKO = DateTimeFormatter.ofPattern("yy/M/d");


	//
	// BigDecimal
	//
	public static BigDecimal toBigDecimal(String string) {
		if (string.equals("-") || string.isEmpty()) {
			return NO_VALUE;
		}
		// for aountJPY of tradehistor(INVST)
		if (string.contains("(")) {
			string = string.substring(0, string.indexOf("("));
		}
		var ret = new BigDecimal(string.replace(",", ""));

		return ret.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : ret.stripTrailingZeros();
	}
	private static final BigDecimal NO_VALUE = new BigDecimal("0");


	//
	// Currency
	//
	public static Currency toCurrency(String string) {
		var ret = currencyMap.get(string);

		if (ret == null) {
			logger.error("Unexpeced string");
			logger.error("  string  {}!", string);
			throw new UnexpectedException("Unexpeced string");
		}
		return ret;
	}

	private static final Map<String, Currency> currencyMap = Map.ofEntries(
		Map.entry("ＵＳドル", Currency.USD),
		Map.entry("米ドル",   Currency.USD),
		Map.entry("円",       Currency.JPY),
		Map.entry("USドル",   Currency.USD),
		Map.entry("-",        Currency.NONE));


	//
	// Fund Code
	//
	public static String toFundCode(String name) {
		// for NIKKO
		if (FUND_SUBSTITUTE_MAP.containsKey(name)) {
			name = FUND_SUBSTITUTE_MAP.get(name);
		}

		{
			var key   = StringUtil.toFullWidth(name);
			var value = FUND_NAME_MAP.get(key);
			if (value != null) {
				return value;
			}
		}

		{
			var key   = StringUtil.toFullWidth(name.replace(" ", ""));
			var value = FUND_NAME_MAP.get(key);
			if (value != null) {
				return value;
			}
		}

		// for RAKUTEN
		{
			var pos = name.lastIndexOf("(");
			if (pos != -1) {
				var key = StringUtil.toFullWidth(name.substring(0, pos).replace(" ", ""));
				var value = FUND_NAME_MAP.get(key);
				if (value != null) {
					return value;
				}
			}
		}

		logger.error("Unexpected name");
		logger.error("  name   {}!", name);
		throw new UnexpectedException("Unexpected name");
	}
	private static final Map<String, String> FUND_NAME_MAP = new HashMap<String, String>();
	//                       name    isinCode
	static {
		var dupNameSet = new HashSet<String>();
		for(var e: StorageJITA.FundInfoJITA.getList()) {
			var name = e.name;
			if (FUND_NAME_MAP.containsKey(name)) {
				dupNameSet.add(name);
			} else {
				FUND_NAME_MAP.put(e.name, e.isinCode);
			}
		}
		dupNameSet.forEach(o -> FUND_NAME_MAP.remove(o));
	}
	private static final Map<String, String> FUND_SUBSTITUTE_MAP = Map.ofEntries(
	//                       key     correct name
		Map.entry(
			"ｉＴｒｕｓｔ　ロボ",
			"ｉＴｒｕｓｔロボ"),
		Map.entry(
			"ｅＭＡＸＩＳ　Ｎｅｏ　バーチャルリアリテ",
			"ｅＭＡＸＩＳ　Ｎｅｏバーチャルリアリティ"),
		Map.entry(
			"大和デジタル情報通信革命：０１０１",
			"デジタル情報通信革命"),
		Map.entry(
			"ｉＦｒｅｅＮＥＸＴ　ＦＡＮＧインデックス",
			"ｉＦｒｅｅＮＥＸＴ　ＦＡＮＧ＋インデックス"),
		Map.entry(
			"ｅＭＡＸＩＳ　Ｓｌｉｍ国内株式　日経平均",
			"ｅＭＡＸＩＳ　Ｓｌｉｍ国内株式（日経平均）"),
		Map.entry(
			"ｅＭＡＸＩＳ　Ｓｌｉｍ国内株式ＴＯＰＩＸ",
			"ｅＭＡＸＩＳ　Ｓｌｉｍ国内株式（ＴＯＰＩＸ）"),

		Map.entry("XX", "XX")
	);



	//
	// Stock or Fund
	//
	public static String toName(String code) {
		String ret = NAME_MAP.get(code);

		if (ret == null) {
			logger.error("Unexpeced code");
			logger.error("  code  {}!", code);
			throw new UnexpectedException("Unexpeced code");
		}
		return ret;
	}
	private static final Map<String, String> NAME_MAP = new HashMap<String, String>();
	//                       code    name
	static {
		StorageJPX.StockCodeNameJPX.getList().stream().forEach(o -> NAME_MAP.put(o.stockCode, o.name));
		StorageStockUS.StockCodeNameUS.getList().stream().forEach(o -> NAME_MAP.put(o.stockCode, o.name));
		StorageJITA.FundInfoJITA.getList().stream().forEach(o -> NAME_MAP.put(o.isinCode, o.name));
	}

}