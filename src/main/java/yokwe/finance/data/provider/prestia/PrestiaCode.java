package yokwe.finance.data.provider.prestia;

import java.util.regex.Pattern;

public class PrestiaCode {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	// 11020021
	// 32040235

	private static final Pattern PAT_PRESTIA_CODE = Pattern.compile("[1-9][0-9]{7}");

	public static boolean isValidCode(String string) {
		if (string == null) {
			return false;
		}

		var m = PAT_PRESTIA_CODE.matcher(string);
		return m.matches();
	}

	public static void main(String[] args) {
		logger.info("START");

		{
			for(var e: StoragePrestia.TradingFundPrestia.getList()) {
				if (!isValidCode(e.prstCode)) {
					logger.info("XX  {}  {}", e.prstCode, e.name);
				}
			}
		}

		logger.info("STOP");
	}

}
