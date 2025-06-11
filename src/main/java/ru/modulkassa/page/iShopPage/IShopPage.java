package ru.modulkassa.page.iShopPage;

import ru.modulkassa.apiClient.KkmApiClient;
import ru.modulkassa.dto.user.User;
import ru.modulkassa.page.DocumentPage;

public class IShopPage<T extends IShopPage> extends DocumentPage {

	public IShopPageTable goToTable() {
		return new IShopPageTable();
	}

	public T unblockSlotId(User admin, String kkmSlotId) {
		KkmApiClient.unblockSlotId(admin, kkmSlotId);
		return (T) this;
	}
}
