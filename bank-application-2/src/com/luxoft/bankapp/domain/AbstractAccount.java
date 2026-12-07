package com.luxoft.bankapp.domain;

import java.io.Serializable;

import com.luxoft.bankapp.exceptions.NotEnoughFundsException;
import com.luxoft.bankapp.utils.Params;

/**
 * Base class of the account hierarchy.
 * <p>
 * Holds what every account has (id, balance, currency) and the deposit and
 * withdraw logic. How much can be withdrawn is the one thing that differs
 * between account kinds, so each subclass supplies it through
 * {@link #maximumAmountToWithdraw()}: there is no type field to switch on.
 */
public abstract class AbstractAccount implements Account, Serializable, Cloneable {

	private static final long serialVersionUID = -2272551373694344386L;

	private final int id;
	private double balance;
	private Currency currency;

	protected AbstractAccount(int id, double amount) {
		this(id, amount, null);
	}

	protected AbstractAccount(int id, double amount, Currency currency) {
		this.id = id;
		this.balance = amount;
		this.currency = currency;
	}

	@Override
	public void deposit(final double amount) {
		if (amount < 0) {
			throw new IllegalArgumentException("Cannot deposit a negative amount");
		}
		this.balance += amount;
	}

	@Override
	public void withdraw(final double amount) throws NotEnoughFundsException {
		if (amount < 0) {
			throw new IllegalArgumentException("Cannot withdraw a negative amount");
		}

		if (amount > maximumAmountToWithdraw()) {
			throw new NotEnoughFundsException(id, balance, amount, "Requested amount exceeds the maximum amount to withdraw");
		}

		this.balance -= amount;
	}

	/**
	 * Each kind of account decides how much can be withdrawn from it.
	 */
	@Override
	public abstract double maximumAmountToWithdraw();

	@Override
	public int getId() {
		return id;
	}

	@Override
	public double getBalance() {
		return balance;
	}

	public Currency getCurrency() {
		return currency;
	}

	@Override
    public long decimalValue(){
        return Math.round(balance);
    }

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + id;
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		AbstractAccount other = (AbstractAccount) obj;
		if (id != other.id)
			return false;
		return true;
	}

	/**
	 * Returns a copy of this account. The copy has the same id and balance,
	 * but changing it does not affect the original.
	 * <p>
	 * Overridden with a public method and a covariant return type, so callers
	 * get an AbstractAccount and do not have to catch CloneNotSupportedException.
	 */
	@Override
	public AbstractAccount clone() {
		try {
			AbstractAccount copy = (AbstractAccount) super.clone();
			// deep copy: Currency is mutable, so the copy gets its own instance
			if (currency != null) {
				copy.currency = currency.clone();
			}
			return copy;
		} catch (CloneNotSupportedException e) {
			// cannot happen: AbstractAccount implements Cloneable
			throw new AssertionError(e);
		}
	}

	public static Account parse(Params params) {

        switch (params.get("accountType")){
            case "s": return SavingAccount.parse(params);
            case "c": return CheckingAccount.parse(params);
        }

        return null;
    }

}
