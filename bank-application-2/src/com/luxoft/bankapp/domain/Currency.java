package com.luxoft.bankapp.domain;

import java.io.Serializable;

public class Currency implements Serializable, Cloneable {
	private static final long serialVersionUID = 64023495560719474L;
	private String code;
	private String country;

	public Currency (String code) {
       this.code = code;
    }

    public String getCode() {
	    return code;
	}
    
    public String getCountry() {
		return country;
	}
    
    public void setCode(String code) {
		this.code = code;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	@Override
	public Currency clone() {
		try {
			// shallow copy is enough: code and country are immutable Strings
			return (Currency) super.clone();
		} catch (CloneNotSupportedException e) {
			throw new AssertionError(e);
		}
	}

}
