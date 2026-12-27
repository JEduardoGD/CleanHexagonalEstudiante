package com.mfpe.model.enums;

public enum OrderStatus {
    PENDING,
    PAID,
    CANCELLED;

    public boolean canBePaidOrCancelled(){
        return this == PENDING;
    }

    public boolean canItemBeAdded(){
        return this == PENDING;
    }
    
	public String getStatusStr() {
		String val = null;
		switch (this) {
		default:
			break;
		case PENDING:
			val = "Pending";
			break;
		case PAID:
			val = "Paid";
			break;
		case CANCELLED:
			val = "Cancelled";
			break;
		}
		return val;
	}

}