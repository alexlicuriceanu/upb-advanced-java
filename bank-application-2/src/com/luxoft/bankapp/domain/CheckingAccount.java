package com.luxoft.bankapp.domain;

import java.util.Formatter;
import java.util.Locale;

import com.luxoft.bankapp.exceptions.NotEnoughFundsException;
import com.luxoft.bankapp.exceptions.OverdraftLimitExceededException;
import com.luxoft.bankapp.utils.Params;

public class CheckingAccount extends AbstractAccount {

	private static final long serialVersionUID = 7922392307762434334L;
	private double overdraft;

	public CheckingAccount(int id, double amount, double overdraft) {
		this(id, amount, overdraft, null);
	}

	public CheckingAccount(int id, double amount, double overdraft, Currency currency) {
		super(id, amount, currency);
		this.overdraft = checkOverdraft(overdraft);
	}

	public double getOverdraft() {
		return overdraft;
	}

	/**
	 * Changes the overdraft limit, for example on an account cloned from
	 * {@link AccountCache}, which starts with an overdraft of 0.
	 *
	 * @throws IllegalArgumentException if the overdraft is negative
	 */
	public void setOverdraft(double overdraft) {
		this.overdraft = checkOverdraft(overdraft);
	}
	
	// private, so the constructor does not call a method a subclass could override
	private static double checkOverdraft(double overdraft) {
		if (overdraft < 0) {
			throw new IllegalArgumentException("Overdraft cannot be negative");
		}
		return overdraft;
	}

	/**
	 * A checking account can go below zero, down to minus the overdraft.
	 */
	@Override
	public double maximumAmountToWithdraw() {
		return getBalance() + overdraft;
	}

	@Override
    public void withdraw(double value) throws OverdraftLimitExceededException {
        try {
            super.withdraw(value);
        } catch (NotEnoughFundsException notEnoughFundsException) {
            throw new OverdraftLimitExceededException(notEnoughFundsException, overdraft);
        }
    }

	@Override
	public CheckingAccount clone() {
		return (CheckingAccount) super.clone();
	}

	@Override
	public String toString() {
		Formatter fmt = new Formatter(Locale.US);
		String stringAccount = fmt.format("Checking account %d, balance: %.2f, overdraft: %.2f", getId(), getBalance(), overdraft).toString();
		fmt.close();
		return stringAccount;
	}

	public static Account parse(Params params) {
		String id = params.get("id");
		String balance = params.get("balance");
		String overdraft = params.get("overdraft");
		String currency = params.get("currency");
        return new CheckingAccount(
        		Integer.parseInt(id),
                Double.parseDouble(balance),
                Double.parseDouble(overdraft),
                new Currency(currency));
    }
}
