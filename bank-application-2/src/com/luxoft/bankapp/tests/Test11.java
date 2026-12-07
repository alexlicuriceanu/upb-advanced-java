package com.luxoft.bankapp.tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import com.luxoft.bankapp.domain.AbstractAccount;
import com.luxoft.bankapp.domain.AccountCache;
import com.luxoft.bankapp.domain.CheckingAccount;
import com.luxoft.bankapp.domain.Currency;
import com.luxoft.bankapp.domain.SavingAccount;
import com.luxoft.bankapp.exceptions.NotEnoughFundsException;
import com.luxoft.bankapp.exceptions.OverdraftLimitExceededException;

public class Test11 {

	@Before
	public void loadCache() {
		AccountCache.loadCache();
	}

	// --- clone() contract on AbstractAccount ---

	@Test
	public void testCloneSavingAccount() {
		SavingAccount original = new SavingAccount(1, 1000.0);
		SavingAccount copy = original.clone();

		assertNotSame(original, copy);                 // x.clone() != x
		assertSame(original.getClass(), copy.getClass()); // same class
		assertEquals(original, copy);                  // x.clone().equals(x)
		assertEquals(1, copy.getId());
		assertEquals(1000.0, copy.getBalance(), 0);
		assertEquals(AbstractAccount.SAVING_ACCOUNT_TYPE, copy.getType());
	}

	@Test
	public void testCloneCheckingAccount() {
		CheckingAccount original = new CheckingAccount(2, 500.0, 100.0);
		CheckingAccount copy = original.clone();

		assertNotSame(original, copy);
		assertSame(original.getClass(), copy.getClass());
		assertEquals(original, copy);
		assertEquals(500.0, copy.getBalance(), 0);
		assertEquals(100.0, copy.overdraft, 0);
		assertEquals(AbstractAccount.CHECKING_ACCOUNT_TYPE, copy.getType());
	}

	@Test
	public void testCloneIsIndependentOfOriginal() throws NotEnoughFundsException {
		CheckingAccount original = new CheckingAccount(3, 500.0, 100.0);
		CheckingAccount copy = original.clone();

		copy.deposit(250.0);
		copy.overdraft = 400.0;

		assertEquals(500.0, original.getBalance(), 0);
		assertEquals(100.0, original.overdraft, 0);
		assertEquals(750.0, copy.getBalance(), 0);
	}

	@Test
	public void testCloneCopiesCurrencyDeeply() {
		SavingAccount original = new SavingAccount(4, 100.0, new Currency("EUR"));
		SavingAccount copy = original.clone();

		assertNotSame(original.getCurrency(), copy.getCurrency());
		assertEquals("EUR", copy.getCurrency().getCode());

		copy.getCurrency().setCode("USD");
		assertEquals("EUR", original.getCurrency().getCode());
	}

	// --- AccountCache ---

	@Test
	public void testCloneSavingAccountFromCache() {
		AbstractAccount account = AccountCache.cloneAccount(AccountCache.SAVING);

		assertTrue(account instanceof SavingAccount);
		assertEquals(AbstractAccount.SAVING_ACCOUNT_TYPE, account.getType());
		assertEquals(0, account.getId());
		assertEquals(0.0, account.getBalance(), 0);
		assertEquals(0.0, account.maximumAmountToWithdraw(), 0);
	}

	@Test
	public void testCloneCheckingAccountFromCache() {
		AbstractAccount account = AccountCache.cloneAccount(AccountCache.CHECKING);

		assertTrue(account instanceof CheckingAccount);
		assertEquals(AbstractAccount.CHECKING_ACCOUNT_TYPE, account.getType());
		assertEquals(0, account.getId());
		assertEquals(0.0, account.getBalance(), 0);
		assertEquals(0.0, ((CheckingAccount) account).overdraft, 0);
		assertEquals(0.0, account.maximumAmountToWithdraw(), 0);
	}

	@Test
	public void testEachRequestGetsANewAccount() {
		AbstractAccount first = AccountCache.cloneAccount(AccountCache.SAVING);
		AbstractAccount second = AccountCache.cloneAccount(AccountCache.SAVING);

		assertNotSame(first, second);
	}

	@Test
	public void testChangingAClonedAccountDoesNotChangeThePrototype() throws OverdraftLimitExceededException {
		CheckingAccount account = (CheckingAccount) AccountCache.cloneAccount(AccountCache.CHECKING);
		account.deposit(1000.0);
		account.overdraft = 200.0;
		account.withdraw(1100.0);
		assertEquals(-100.0, account.getBalance(), 0);

		// a fresh clone still has every value at 0
		CheckingAccount fresh = (CheckingAccount) AccountCache.cloneAccount(AccountCache.CHECKING);
		assertEquals(0.0, fresh.getBalance(), 0);
		assertEquals(0.0, fresh.overdraft, 0);
	}

	@Test(expected = NotEnoughFundsException.class)
	public void testClonedSavingAccountStartsEmpty() throws NotEnoughFundsException {
		AccountCache.cloneAccount(AccountCache.SAVING).withdraw(1.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testCloneUnknownType() {
		AccountCache.cloneAccount("x");
	}
}
