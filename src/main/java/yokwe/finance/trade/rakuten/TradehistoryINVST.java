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

class TradehistoryINVST extends ConverterBase {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	private static final String REGEX = "tradehistory\\(INVST\\)_2[0-9]{7}.csv";

	protected TradehistoryINVST() {
		super(REGEX);
	}

	@Override
	public List<Trade> process(Path path) {
		logger.info("path  {}", path);
		var list = CSVUtil.read(CSV.class).withCharset(CSV.CHARSET).file(path.toFile());
		logger.info("list  {}", list.size());

		var ret = new ArrayList<Trade>(list.size());

		for(var e: list) {
			var tradeDate      = toLocalDate(e.tradeDate);
			var settlementDate = toLocalDate(e.settlementDate);
			var brokerage      = Brokerage.RAKUTEN;
			var currency       = toCurrency(e.currency);
			var operation      = toOperation(e.trade);
			var code           = toFundCode(e.name);
			var units          = toBigDecimal(e.units);
			var value          = toBigDecimal(e.amountJPY);
			var name           = toName(code);

			if (currency != Currency.JPY) {
				logger.error("Unexpeced currency");
				logger.error("  currency  {}!", currency);
				throw new UnexpectedException("Unexpeced currency");
			}

			ret.add(Trade.getInstanceFund(tradeDate, settlementDate, brokerage, currency, operation, code, units, value, name));
		}

//		for(var e: ret) {
//			logger.info("XX  {}", e);
//		}

		logger.info("ret   {}", ret.size());

		return ret;
	}


	public static class CSV {
		public static final Charset CHARSET = Charset.forName("SHIFT_JIS");

		@CSVUtil.ColumnName("約定日")                      public String tradeDate;
		@CSVUtil.ColumnName("受渡日")                      public String settlementDate;
		@CSVUtil.ColumnName("ファンド名")                  public String name;
		@CSVUtil.ColumnName("分配金")                      public String dividend;
		@CSVUtil.ColumnName("口座")                        public String account;
		@CSVUtil.ColumnName("取引")                        public String trade;
		@CSVUtil.ColumnName("買付方法")                    public String buyType;
		@CSVUtil.ColumnName("数量［口］")                  public String units;
		@CSVUtil.ColumnName("単価")                        public String unitPrice;
		@CSVUtil.ColumnName("経費")                        public String fee;
		@CSVUtil.ColumnName("為替レート")                  public String fxRate;
		@CSVUtil.ColumnName("受付金額[現地通貨]")          public String amount;
		@CSVUtil.ColumnName("受渡金額/(ポイント利用)[円]") public String amountJPY;
		@CSVUtil.ColumnName("決済通貨")                    public String currency;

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
		Map.entry("買付", Operation.BUY),
		Map.entry("解約", Operation.SELL)
		);

}