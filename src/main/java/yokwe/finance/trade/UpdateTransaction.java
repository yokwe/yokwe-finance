package yokwe.finance.trade;

import java.util.List;

import yokwe.util.StringUtil;
import yokwe.util.libreoffice.LibreOffice;
import yokwe.util.libreoffice.SpreadSheet;

public class UpdateTransaction {
	private static final org.slf4j.Logger logger = yokwe.util.LoggerUtil.getLogger();

	public static void main(String[] args) {
		logger.info("START");

		var instance = new UpdateTransaction();

		LibreOffice.initialize();
		instance.update();
		LibreOffice.terminate();

		logger.info("STOP");
	}

	void update() {
		var file = StorageTrade.TradeODS.getFile();
		var url  = StringUtil.toURLString(file);

		logger.info("file  {}", file);
		logger.info("url   {}", url);

		try (SpreadSheet sheets = new SpreadSheet(url, true)) {
			List<String> sheetNameList = sheets.getSheetNameList();
			sheetNameList.sort((a, b) -> a.compareTo(b));

			logger.info("sheetNameList  {}", sheetNameList);
		}

	}
}
