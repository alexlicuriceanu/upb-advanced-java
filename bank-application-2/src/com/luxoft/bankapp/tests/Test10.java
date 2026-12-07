package com.luxoft.bankapp.tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import org.junit.Test;

import com.luxoft.bankapp.domain.AbstractAccount;
import com.luxoft.bankapp.domain.Account;
import com.luxoft.bankapp.domain.AccountFactory;
import com.luxoft.bankapp.domain.CheckingAccount;
import com.luxoft.bankapp.domain.Currency;
import com.luxoft.bankapp.domain.SavingAccount;
import com.luxoft.bankapp.exceptions.NotEnoughFundsException;

public class Test10 {

	@Test
	public void testCreateSavingAccount() throws NotEnoughFundsException {
		SavingAccount account = AccountFactory.createSavingAccount(1, 1000.0);

		assertEquals(1, account.getId());
		assertEquals(1000.0, account.getBalance(), 0);
		assertEquals(AbstractAccount.SAVING_ACCOUNT_TYPE, account.getType());
		assertEquals(1000.0, account.maximumAmountToWithdraw(), 0);
		assertNull(account.getCurrency());

		account.deposit(100.0);
		account.withdraw(50.0);
		assertEquals(1050.0, account.getBalance(), 0);
	}

	@Test
	public void testCreateSavingAccountWithCurrency() {
		SavingAccount account = AccountFactory.createSavingAccount(3, 500.0, new Currency("EUR"));

		assertEquals(3, account.getId());
		assertEquals(500.0, account.getBalance(), 0);
		assertEquals("EUR", account.getCurrency().getCode());
		assertEquals("Saving account 3, balance: 500.00", account.toString());
	}

	@Test
	public void testCreateCheckingAccount() throws NotEnoughFundsException {
		CheckingAccount account = AccountFactory.createCheckingAccount(2, 1000.0, 100.0);

		assertEquals(2, account.getId());
		assertEquals(1000.0, account.getBalance(), 0);
		assertEquals(100.0, account.overdraft, 0);
		assertEquals(AbstractAccount.CHECKING_ACCOUNT_TYPE, account.getType());
		assertEquals(1100.0, account.maximumAmountToWithdraw(), 0);
		assertNull(account.getCurrency());

		account.withdraw(1050.0);
		assertEquals(-50.0, account.getBalance(), 0);
	}

	@Test
	public void testCreateCheckingAccountWithCurrency() {
		CheckingAccount account = AccountFactory.createCheckingAccount(4, 1500.0, 200.0, new Currency("USD"));

		assertEquals(4, account.getId());
		assertEquals("USD", account.getCurrency().getCode());
		assertEquals("Checking account 4, balance: 1500.00, overdraft: 200.00", account.toString());
	}

	@Test
	public void testCreateAccountByTypeCode() {
		Account saving = AccountFactory.createAccount("s", 5, 300.0, 0.0);
		Account checking = AccountFactory.createAccount("c", 6, 300.0, 50.0);

		assertTrue(saving instanceof SavingAccount);
		assertEquals(5, saving.getId());
		assertEquals(300.0, saving.maximumAmountToWithdraw(), 0);

		assertTrue(checking instanceof CheckingAccount);
		assertEquals(6, checking.getId());
		assertEquals(350.0, checking.maximumAmountToWithdraw(), 0);
	}

	@Test
	public void testSavingAccountIgnoresOverdraft() {
		Account saving = AccountFactory.createAccount("s", 7, 300.0, 999.0);

		assertEquals(300.0, saving.maximumAmountToWithdraw(), 0);
	}

	@Test
	public void testFactoryAccountsEqualConstructedAccounts() {
		assertEquals(new SavingAccount(8, 100.0), AccountFactory.createSavingAccount(8, 100.0));
		assertEquals(new CheckingAccount(9, 100.0, 10.0), AccountFactory.createCheckingAccount(9, 100.0, 10.0));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testCreateAccountUnknownType() {
		AccountFactory.createAccount("x", 1, 100.0, 0.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testCreateAccountNullType() {
		AccountFactory.createAccount(null, 1, 100.0, 0.0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testCreateCheckingAccountNegativeOverdraft() {
		AccountFactory.createCheckingAccount(1, 100.0, -10.0);
	}

	@Test
	public void testFactoryCannotBeInstantiated() throws Exception {
		Constructor<AccountFactory> constructor = AccountFactory.class.getDeclaredConstructor();
		assertTrue(Modifier.isPrivate(constructor.getModifiers()));
	}
}
