package com.luxoft.bankapp.employees;


public class FinancialSpecialist extends AbstractSpecialist {
	
	@Override
	public boolean makeDecision(double amount, double creditRate, double clientSalary, boolean propertyGuarantee) {
		boolean decision = false;
		if (creditRate <= clientSalary/3) {
			decision = true;
		}
		
		if (null != getNextSpecialist() && decision) {
			System.out.format("Approved at the %s level, passing to next specialist%n", this.getClass().getSimpleName());
			return getNextSpecialist().makeDecision(amount, creditRate, clientSalary, propertyGuarantee);
		}
		
        printFinalDecision(decision);
		
		return decision;
	}

}
