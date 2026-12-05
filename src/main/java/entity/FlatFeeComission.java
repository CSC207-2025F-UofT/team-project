package entity;

public class FlatFeeComission implements CommissionPolicy{
    public Money commissionFor(){
        return Money.ofCents(450);
    }
}
