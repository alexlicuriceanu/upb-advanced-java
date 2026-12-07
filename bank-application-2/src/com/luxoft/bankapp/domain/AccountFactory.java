package com.luxoft.bankapp.domain;
public final class AccountFactory {

	public static final String SAVING_ACCOUNT_CODE = "s";
	public static final String CHECKING_ACCOUNT_CODE = "c";

	private AccountFactory() {
		// static factory: not meant to be instantiated
	}

	public static SavingAccount createSavingAccount(int id, double balance) {
		return new SavingAccount(id, balance);
	}

	public static SavingAccount createSavingAccount(int id, double balance, Currency currency) {
		return new SavingAccount(id, balance, currency);
	}

	public static CheckingAccount createCheckingAccount(int id, double balance, double overdraft) {
		return new CheckingAccount(id, balance, overdraft);
	}

	public static CheckingAccount createCheckingAccount(int id, double balance, double overdraft, Currency currency) {
		return new CheckingAccount(id, balance, overdraft, currency);
	}

	public static Account createAccount(String accountType, int id, double balance, double overdraft) {
		if (SAVING_ACCOUNT_CODE.equals(accountType)) {
			return createSavingAccount(id, balance);
		}
		if (CHECKING_ACCOUNT_CODE.equals(accountType)) {
			return createCheckingAccount(id, balance, overdraft);
		}
		throw new IllegalArgumentException("Unknown account type: " + accountType);
	}
}
