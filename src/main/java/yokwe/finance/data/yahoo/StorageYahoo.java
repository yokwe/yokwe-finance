package yokwe.finance.data.yahoo;

import yokwe.finance.data.StorageData;
import yokwe.finance.data.type.CompanyInfo;
import yokwe.util.Storage;

public class StorageYahoo {
	static final Storage storage = StorageData.storage.getStorage("yahoo");

	//
	// public
	//

	public static final Storage.LoadSaveFileList<CompanyInfo>
		CompanyInfoJP = new Storage.LoadSaveFileList<CompanyInfo>(CompanyInfo.class, storage, "company-info-jp.csv");
	public static final Storage.LoadSaveFileList<CompanyInfo>
		CompanyInfoUS = new Storage.LoadSaveFileList<CompanyInfo>(CompanyInfo.class, storage, "company-info-us.csv");
}
