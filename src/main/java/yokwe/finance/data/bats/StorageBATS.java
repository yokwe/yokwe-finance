package yokwe.finance.data.bats;

import yokwe.finance.data.StorageData;
import yokwe.finance.data.type.StockCodeNameUS;
import yokwe.util.Storage;

public class StorageBATS {
	static final Storage storage = StorageData.storage.getStorage("bats");

	//
	// public
	//
	public static final Storage.LoadSaveFileList<StockCodeNameUS>
		StockCodeName = new Storage.LoadSaveFileList<StockCodeNameUS>(StockCodeNameUS.class, storage, "stock-code-name.csv");

	//
	// package
	//
	static final Storage.LoadSaveFileList<ListedSecurityReport>
		ListedSecurityReport = new Storage.LoadSaveFileList<ListedSecurityReport>(ListedSecurityReport.class, storage, "listed-security-report.csv");
}
