package com.luxoft.bankapp.domain;

import java.util.HashMap;
import java.util.Map;

public final class AccountCache {

	public static final String SAVING = AccountFactory.SAVING_ACCOUNT_CODE;
	public static final String CHECKING = AccountFactory.CHECKING_ACCOUNT_CODE;

	private static final Map<String, AbstractAccount> accountMap = new HashMap<String, AbstractAccount>();

	private AccountCache() {
		// static registry: not meant to be instantiated
	}

	public static void loadCache() {
		accountMap.put(SAVING, AccountFactory.createSavingAccount(0, 0));
		accountMap.put(CHECKING, AccountFactory.createCheckingAccount(0, 0, 0));
	}

	public static AbstractAccount cloneAccount(String accountType) {
		if (accountMap.isEmpty()) {
			throw new IllegalStateException("Account cache is not loaded; call loadCache() first");
		}
		AbstractAccount prototype = accountMap.get(accountType);
		if (prototype == null) {
			throw new IllegalArgumentException("No cached account of type: " + accountType);
		}
		return prototype.clone();
	}
}
