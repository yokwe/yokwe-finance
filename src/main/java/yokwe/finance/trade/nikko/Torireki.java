package yokwe.finance.trade.nikko;

import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import yokwe.finance.trade.type.Currency;
import yokwe.finance.trade.ConverterBase;
import yokwe.finance.trade.type.Brokerage;
import yokwe.finance.trade.type.Operation;
import yokwe.finance.trade.type.Product;
import yokwe.finance.trade.type.Trade;
import yokwe.util.CSVUtil;
import yokwe.util.ToString;
import yokwe.util.UnexpectedException;

public class Torireki extends ConverterBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	private static final String REGEX ="Torireki2[0-9]{7}.csv";

	protected Torireki() {
		super(REGEX);
	}

	@Override
	public List<Trade> process(Path path) {
		logger.info("path  {}", path);

		var list = CSVUtil.read(CSV.class).withCharset(CSV.CHARSET).file(path.toFile());
		logger.info("list  {}", list.size());

		var ret = new ArrayList<Trade>(list.size());
		for(var e: list) {
			var product = toProduct(e.product);

			// process FUND only
			switch(product) {
			case FUND:
				break;
			default:
				continue;
			}

			var tradeDate      = toLocalDate(e.tradeDate);
			var settlementDate = toLocalDate(e.settlementDate);
			var brokerage      = Brokerage.NIKKO;
			var currency       = Currency.JPY;
			var operation      = toOperation(e.trade);
			var code           = toFundCode(e.name);
			var units          = toBigDecimal(e.units);
			var name           = toName(code);

			BigDecimal value;
			if (operation == Operation.BUY) {
				value = toBigDecimal(e.withdraw);
			} else if (operation == Operation.SELL) {
				value = toBigDecimal(e.deposit);
			} else {
				logger.error("Unexpected operation");
				logger.error("  operation {}!", operation);
				throw new UnexpectedException("Unexpected string");
			}


			ret.add(Trade.getInstanceFund(tradeDate, settlementDate, brokerage, currency, operation, code, units, value, name));
		}

		logger.info("ret   {}", ret.size());

		return ret;
	}

	public static class CSV {
		public static final Charset CHARSET = Charset.forName("SHIFT_JIS");

		@CSVUtil.ColumnName("受渡日")                      public String settlementDate;
		@CSVUtil.ColumnName("約定日")                      public String tradeDate;
		@CSVUtil.ColumnName("商品等")                      public String product;
		@CSVUtil.ColumnName("取引種類")                    public String trade;
		@CSVUtil.ColumnName("銘柄名（ファンド名）")        public String name;
		@CSVUtil.ColumnName("銘柄コード")                  public String code;
		@CSVUtil.ColumnName("口座")                        public String account;
		@CSVUtil.ColumnName("数量")                        public String units;
		@CSVUtil.ColumnName("単価")                        public String unitPrice;
		@CSVUtil.ColumnName("支払（出金）")                public String withdraw;
		@CSVUtil.ColumnName("預り（入金）")                public String deposit;
		@CSVUtil.ColumnName("MRF・お預り金残高")           public String balance;
		@CSVUtil.ColumnName("摘要")                        public String note;

		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}
	}

	static Product toProduct(String string) {
		var ret = PRODUCT_MAP.get(string);
		if (ret != null) {
			return ret;
		}
		logger.error("Unexpected string");
		logger.error("  string {}!", string);
		throw new UnexpectedException("Unexpected string");
	}
	private static final Map<String, Product> PRODUCT_MAP = Map.ofEntries(
		Map.entry("---",                      Product.OTHER),
		Map.entry("MRF等",                    Product.MRF),
		Map.entry("外貨建MMF",                Product.MMF),
		Map.entry("外国株式",                 Product.STOCK),
		Map.entry("外国債券",                 Product.BOND),
		Map.entry("国内投資信託（累積投資）", Product.FUND),
		Map.entry("償還金（外国債券）",       Product.BOND),
		Map.entry("信用",                     Product.STOCK_MARGIN),
		Map.entry("入出金",                   Product.CASH),
		Map.entry("分配金（外国投信）",       Product.STOCK),
		Map.entry("利金（外国債券）",         Product.BOND)
	);

	static Operation toOperation(String string) {
		var ret = OPERATION_MAP.get(string);
		if (ret != null) {
			return ret;
		}
		logger.error("Unexpected string");
		logger.error("  string {}!", string);
		throw new UnexpectedException("Unexpected string");
	}
	private static final Map<String, Operation> OPERATION_MAP = Map.ofEntries(
		// Only for FUND
		Map.entry("買付", Operation.BUY),
		Map.entry("解約", Operation.SELL)
	);


}
