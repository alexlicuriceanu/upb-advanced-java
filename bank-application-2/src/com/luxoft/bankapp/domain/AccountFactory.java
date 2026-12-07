package com.luxoft.bankapp.domain;

/**
 * Static factory for creating bank accounts.
 * <p>
 * Callers ask for a saving or checking account through descriptive method
 * names instead of calling the account constructors directly. The generic
 * {@link #createAccount(String, int, double, double)} method picks the
 * account class from a type code ("s" for saving, "c" for checking), the
 * same codes used in files/clients.txt.
 */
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

	/**
	 * Creates an account of the type given by its code.
	 *
	 * @param accountType "s" for a saving account, "c" for a checking account
	 * @param overdraft   used for checking accounts only; ignored for saving accounts
	 * @throws IllegalArgumentException if the type code is null or unknown
	 */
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
