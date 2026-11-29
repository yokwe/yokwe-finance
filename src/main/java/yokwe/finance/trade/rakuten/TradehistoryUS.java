package yokwe.finance.trade.rakuten;

import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import yokwe.finance.trade.ConverterBase;
import yokwe.finance.trade.type.Brokerage;
import yokwe.finance.trade.type.Currency;
import yokwe.finance.trade.type.Operation;
import yokwe.finance.trade.type.Trade;
import yokwe.util.CSVUtil;
import yokwe.util.ToString;
import yokwe.util.UnexpectedException;

class TradehistoryUS extends ConverterBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	private static final String REGEX = "tradehistory\\(US\\)_2[0-9]{7}.csv";

	protected TradehistoryUS() {
		super(REGEX);
	}

	@Override
	public List<Trade> process(Path path) {
		logger.info("path  {}", path);
		var list = CSVUtil.read(CSV.class).withCharset(CSV.CHARSET).file(path.toFile());
		logger.info("list  {}", list.size());

		var ret = new ArrayList<Trade>(list.size());

		for(var e: list) {
			var trade = e.tradeTypeB.isBlank() ? e.tradeTypeA : e.tradeTypeB;

			var tradeDate      = toLocalDate(e.tradeDate);
			var settlementDate = toLocalDate(e.settlementDate);
			var brokerage      = Brokerage.RAKUTEN;
			var currency       = Currency.USD;
			var operation      = toOperation(trade);
			var code           = e.stockCode;
			var units          = toBigDecimal(e.units);
			var value          = toBigDecimal(e.amountB);
			var name           = toName(code);

			ret.add(Trade.getInstanceStock(tradeDate, settlementDate, brokerage, currency, operation, code, units, value, name));
		}

		logger.info("ret   {}", ret.size());
		return ret;
	}


	public static class CSV {
		public static final Charset CHARSET = Charset.forName("SHIFT_JIS");

		@CSVUtil.ColumnName("約定日")              public String tradeDate;
		@CSVUtil.ColumnName("受渡日")              public String settlementDate;
		@CSVUtil.ColumnName("ティッカー")          public String stockCode;
		@CSVUtil.ColumnName("銘柄名")              public String stockName;
		@CSVUtil.ColumnName("口座")                public String accountType;
		@CSVUtil.ColumnName("取引区分")            public String tradeTypeA;
		@CSVUtil.ColumnName("売買区分")            public String tradeTypeB;
		@CSVUtil.ColumnName("信用区分")            public String marginType;
		@CSVUtil.ColumnName("弁済期限")            public String marginDate;
		@CSVUtil.ColumnName("決済通貨")            public String currenty;
		@CSVUtil.ColumnName("数量［株］")          public String units;
		@CSVUtil.ColumnName("単価［USドル］")      public String unitPrice;
		@CSVUtil.ColumnName("約定代金［USドル］")  public String amountA;
		@CSVUtil.ColumnName("為替レート")          public String fxRate;
		@CSVUtil.ColumnName("手数料［USドル］")    public String fee;
		@CSVUtil.ColumnName("税金［USドル］")      public String tax;
		@CSVUtil.ColumnName("受渡金額［USドル］")  public String amountB;
		@CSVUtil.ColumnName("受渡金額［円］")      public String amountBJPY;

		@Override
		public String toString() {
			return ToString.withFieldName(this);
		}
	}

	public static Operation toOperation(String string) {
		var ret = OPERATION_MAP.get(string);

		if (ret == null) {
			logger.error("Unexpeced string");
			logger.error("  string  {}!", string);
			throw new UnexpectedException("Unexpeced string");
		}

		return ret;
	}
	private static Map<String, Operation> OPERATION_MAP = Map.ofEntries(
		// 現物取引
		Map.entry("買付", Operation.BUY),
		Map.entry("売付", Operation.SELL),
		// 移管
		Map.entry("出庫", Operation.TRANSFER_OUT),
		Map.entry("入庫", Operation.TRANSFER_IN)
	);

}