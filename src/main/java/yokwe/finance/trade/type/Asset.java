package yokwe.finance.trade.type;

import java.math.BigDecimal;
import java.util.Comparator;

import yokwe.finance.data.provider.prestia.PrestiaCode;
import yokwe.finance.data.type.ISINCode;
import yokwe.finance.data.type.StockCodeJP;
import yokwe.finance.data.type.StockCodeUS;
import yokwe.util.ToString;
import yokwe.util.UnexpectedException;

public class Asset implements Comparable<Asset> {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public Asset getStockJP(Brokerage brokerage, String code, BigDecimal units, BigDecimal value) {
		if (!StockCodeJP.isValidCode(code)) {
			logger.error("Unexpected code");
			logger.error("  {}  {}  {}  {}", brokerage, code, units, value);
			throw new UnexpectedException("Unexpected code");
		}

		return new Asset(brokerage, Currency.JPY, Product.STOCK, code, units, value);
	}
	public Asset getStockUS(Brokerage brokerage, String code, BigDecimal units, BigDecimal value) {
		if (!StockCodeUS.isValidCode(code)) {
			logger.error("Unexpected code");
			logger.error("  {}  {}  {}  {}", brokerage, code, units, value);
			throw new UnexpectedException("Unexpected code");
		}

		return new Asset(brokerage, Currency.USD, Product.STOCK, code, units, value);
	}
	public Asset getFundJP(Brokerage brokerage, String code, BigDecimal units, BigDecimal value) {
		if (!ISINCode.isValidCode(code)) {
			logger.error("Unexpected code");
			logger.error("  {}  {}  {}  {}", brokerage, code, units, value);
			throw new UnexpectedException("Unexpected code");
		}
		return new Asset(brokerage, Currency.JPY, Product.FUND, code, units, value);
	}
	public Asset getFundPrestia(String code, Currency currency, BigDecimal units, BigDecimal value) {
		if (!PrestiaCode.isValidCode(code)) {
			logger.error("Unexpected code");
			logger.error("  {}  {}  {}  {}", brokerage, code, units, value);
			throw new UnexpectedException("Unexpected code");
		}
		return new Asset(Brokerage.PRESTIA, currency, Product.FUND, code, units, value);
	}

	public Brokerage  brokerage;
	public Currency   currency;
	public Product    product;

	public String     code;      // sockCode5, ticker symbol, isinCode, prstCode
	public BigDecimal units;

	public BigDecimal value;     // after tax and fee

	private Asset(Brokerage brokerage, Currency currency, Product product, String code, BigDecimal units, BigDecimal value) {
		this.brokerage = brokerage;
		this.currency  = currency;
		this.product   = product;
		this.code      = code;
		this.units     = units;
		this.value     = value;
	}

	@Override
	public String toString() {
		return ToString.withFieldName(this);
	}


	@Override
	public int compareTo(Asset that) {
		return ASSET_COMPARATOR.compare(this, that);
	}

	//
	// Comparator
	//
	private static final Comparator<Asset> ASSET_COMPARATOR = Comparator.
		comparing(Asset::brokerage).
		thenComparing(Asset::currency).
		thenComparing(Asset::product).
		thenComparing(Asset::code);

	public Brokerage brokerage() {
		return brokerage;
	}
	public Currency currency() {
		return currency;
	}
	public Product product() {
		return product;
	}
	public String code() {
		return code;
	}

}