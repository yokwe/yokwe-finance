package yokwe.finance.data.mizuho;

import yokwe.finance.data.StorageData;
import yokwe.finance.data.type.FXRate;
import yokwe.util.Storage;

public class StorageMizuho {
	static final Storage storage = StorageData.storage.getStorage("mizuho");

	//
	// public
	//

	public static final Storage.LoadSaveFileList<FXRate>
		FXRate = new Storage.LoadSaveFileList<FXRate>(FXRate.class, storage, "fx-rate.csv");

	//
	// package
	//

	static final Storage.LoadSaveFileString
		Quote = new Storage.LoadSaveFileString(storage, "quote.csv");

	// quote
}
