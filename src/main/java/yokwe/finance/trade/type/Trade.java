package yokwe.finance.trade.type;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import yokwe.util.ToString;
import yokwe.util.UnexpectedException;

public class Trade implements Comparable<Trade> {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static Trade getInstanceDiv(
		LocalDate  date,
		Brokerage  brokerage,
		Currency   currency,
		Product    product,
		String     code,
		BigDecimal units,
		BigDecimal value,
		String     name
		) {
		var ret = new Trade();

		ret.tradeDate = ret.settlementDate = date;
		ret.brokerage = brokerage;
		ret.currency  = currency;
		ret.product   = product;
		ret.operation = Operation.DIVIDEND;
		ret.code      = code;
		ret.units     = units;
		ret.value     = value;
		ret.name      = name;

		return ret;
	}

	public static Trade getInstanceFund(
		LocalDate  tradeDate,
		LocalDate  settlementDate,
		Brokerage  brokerage,
		Currency   currency,
		Operation  operation,
		String     code,
		BigDecimal units,
		BigDecimal value,
		String     name
		) {
		var ret = new Trade();

		ret.tradeDate      = tradeDate;
		ret.settlementDate = settlementDate;
		ret.brokerage      = brokerage;
		ret.currency       = currency;
		ret.product        = Product.FUND;
		ret.operation      = operation;
		ret.code           = code;
		ret.units          = units;
		ret.value          = value;
		ret.name           = name;

		return ret;
	}

	public static Trade getInstanceStock(
		LocalDate  tradeDate,
		LocalDate  settlementDate,
		Brokerage  brokerage,
		Currency   currency,
		Operation  operation,
		String     code,
		BigDecimal units,
		BigDecimal value,
		String     name
		) {
		var ret = new Trade();

		ret.tradeDate      = tradeDate;
		ret.settlementDate = settlementDate;
		ret.brokerage      = brokerage;
		ret.currency       = currency;
		ret.product        = Product.STOCK;
		ret.operation      = operation;
		ret.code           = code;
		ret.units          = units;
		ret.value          = value;
		ret.name           = name;

		return ret;
	}


	public LocalDate  tradeDate;
	public LocalDate  settlementDate;

	public Brokerage  brokerage;
	public Currency   currency;
	public Product    product;

	public Operation  operation;

	public String     code;      // stockCode5, ticker symbol, isinCode, prstCode
	public BigDecimal units;
	public BigDecimal value;     // after tax and fee

	public String     name;

	@Override
	public String toString() {
		return ToString.withFieldName(this);
	}


	//
	// Comparator
	//

	private static final Comparator<Trade> TRADE_COMPARATOR = Comparator.
		// omit name from Comparator because it derived from code
		comparing(Trade::tradeDate).
		thenComparing(Trade::settlementDate).
		thenComparing(Trade::brokerage).
		thenComparing(Trade::currency).
		thenComparing(Trade::product).
		thenComparing(Trade::operation).
		thenComparing(Trade::code).
		thenComparing(Trade::units).
		thenComparing(Trade::value);
	public LocalDate tradeDate() {
		return tradeDate;
	}
	public LocalDate settlementDate() {
		return settlementDate;
	}
	public Brokerage brokerage() {
		return brokerage;
	}
	public Currency currency() {
		return currency;
	}
	public Product product() {
		return product;
	}
	public Operation operation() {
		return operation;
	}
	public String code() {
		return code;
	}
	public BigDecimal units() {
		return units;
	}
	public BigDecimal value() {
		return value;
	}


	@Override
	public boolean equals(Object o) {
		if (o != null && o instanceof Trade) {
			return TRADE_COMPARATOR.compare(this, (Trade)o) == 0;
		} else {
			return false;
		}
	}

	@Override
	public int compareTo(Trade that) {
		return TRADE_COMPARATOR.compare(this, that);
	}

	public static List<Trade> normalize(List<Trade> list) {
		var map = new HashMap<String, Trade>();

		boolean modified = false;
		for(var e: list) {
			var key = e.tradeDate.toString() + e.brokerage.toString() + e.product.toString() + e.operation.toString() + e.code;
			if (map.containsKey(key)) {
				// merge
				var old = map.get(key);

//				logger.info("  new  {}", e.toString());
//				logger.info("  old  {}", old.toString());

				switch (e.operation) {
				case BUY :
				case SELL:
				case SELL_TO_CLOSE:
					old.units = old.units.add(e.units);
					old.value = old.value.add(e.value);
					modified = true;
					break;
				case DIVIDEND:
					old.value = old.value.add(e.value);
					modified = true;
					break;
				default:
					logger.error("Unexpected operation");
					logger.error("  operation  {}", e.operation);
					logger.error("  new  {}", e.toString());
					logger.error("  old  {}", old.toString());
					throw new UnexpectedException("");
				}
			} else {
				map.put(key, e);
			}
		}

		var ret = new ArrayList<Trade>(modified ? map.values() : list);
		Collections.sort(ret); // for HashMap
		return ret;
	}
}