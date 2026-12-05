package entity;

public interface CommissionPolicy {

    Money commissionFor() throws IllegalArgumentException;
}
