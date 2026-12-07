package com.luxoft.bankapp.tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

import com.luxoft.bankapp.domain.Account;
import com.luxoft.bankapp.domain.Bank;
import com.luxoft.bankapp.domain.CheckingAccount;
import com.luxoft.bankapp.domain.Client;
import com.luxoft.bankapp.domain.Gender;
import com.luxoft.bankapp.domain.SavingAccount;
import com.luxoft.bankapp.exceptions.ClientExistsException;
import com.luxoft.bankapp.exceptions.OverdraftLimitExceededException;
import com.luxoft.bankapp.service.BankService;

public class Test12 {

	// --- hierarchy instead of a type tag ---

	@Test
	public void testMaximumAmountToWithdrawComesFromTheSubclass() {
		Account saving = new SavingAccount(1, 300.0);
		Account checking = new CheckingAccount(2, 300.0, 200.0);

		assertEquals(300.0, saving.maximumAmountToWithdraw(), 0);
		assertEquals(500.0, checking.maximumAmountToWithdraw(), 0);
	}

	@Test
	public void testCheckingAccountOverdraftAccessors() {
		CheckingAccount account = new CheckingAccount(3, 100.0, 50.0);
		assertEquals(50.0, account.getOverdraft(), 0);

		account.setOverdraft(150.0);
		assertEquals(150.0, account.getOverdraft(), 0);
		assertEquals(250.0, account.maximumAmountToWithdraw(), 0);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testSetNegativeOverdraft() {
		new CheckingAccount(4, 100.0, 50.0).setOverdraft(-1.0);
	}

	@Test
	public void testOverdraftExceptionCarriesDetails() {
		CheckingAccount account = new CheckingAccount(5, 100.0, 50.0);
		try {
			account.withdraw(200.0);
		} catch (OverdraftLimitExceededException e) {
			assertEquals(5, e.getId());
			assertEquals(100.0, e.getBalance(), 0);
			assertEquals(200.0, e.getAmount(), 0);
			assertEquals(50.0, e.getOverdraft(), 0);
			return;
		}
		throw new AssertionError("Expected OverdraftLimitExceededException");
	}

	// --- encapsulated client accounts ---

	@Test(expected = UnsupportedOperationException.class)
	public void testClientAccountsAreReadOnly() {
		Client client = new Client("Smith John", Gender.MALE, new SavingAccount(6, 100.0));
		client.getAccounts().add(new SavingAccount(7, 100.0));
	}

	@Test
	public void testSetAccountsCopiesTheSet() {
		Client client = new Client("Smith John", Gender.MALE);
		Set<Account> accounts = new HashSet<Account>();
		accounts.add(new SavingAccount(8, 100.0));
		client.setAccounts(accounts);

		accounts.add(new SavingAccount(9, 100.0));

		assertEquals(1, client.getAccounts().size());
	}

	// --- anonymous listeners in Bank ---

	@Test
	public void testBankHasNoNamedListenerClasses() {
		assertEquals(0, Bank.class.getDeclaredClasses().length);
	}

	@Test
	public void testListenersAreNotified() throws ClientExistsException {
		Bank bank = new Bank();

		String output = captureOutput(bank, new Client("Smith John", Gender.MALE));

		assertTrue(output.contains("Client added: Smith John"));
		assertTrue(output.contains("Notification email for client Smith John to be sent"));
		assertTrue(output.contains("Client Smith John added on: "));
	}

	@Test
	public void testListenersWorkAfterSerialization() throws Exception {
		File file = File.createTempFile("bank", ".ser");
		file.deleteOnExit();
		BankService.setSerializationFileName(file.getAbsolutePath());
		try {
			Bank bank = new Bank();
			BankService.addClient(bank, new Client("Smith John", Gender.MALE));

			Bank restored = BankService.readBank();
			assertNotNull(restored);
			assertEquals(1, restored.getClients().size());

			String output = captureOutput(restored, new Client("Smith Michelle", Gender.FEMALE));
			assertTrue(output.contains("Client added: Smith Michelle"));
		} finally {
			BankService.setSerializationFileName(null);
		}
	}

	private static String captureOutput(Bank bank, Client client) throws ClientExistsException {
		PrintStream originalOut = System.out;
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		System.setOut(new PrintStream(buffer, true));
		try {
			bank.addClient(client);
		} finally {
			System.setOut(originalOut);
		}
		return buffer.toString();
	}
}
